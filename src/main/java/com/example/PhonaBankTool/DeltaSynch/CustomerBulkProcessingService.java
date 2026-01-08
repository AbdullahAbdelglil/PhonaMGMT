package com.example.PhonaBankTool.DeltaSynch;

import com.example.PhonaBankTool.Audit.model.MWLog;
import com.example.PhonaBankTool.Audit.repository.MWLogRepo;
import com.example.PhonaBankTool.Common.QueryUtil;
import com.example.PhonaBankTool.Common.model.SystemConfig;
import com.example.PhonaBankTool.Common.repo.SystemConfigRepo;
import com.example.PhonaBankTool.DeltaSynch.dto.DeltaCustomerDTO;
import com.example.PhonaBankTool.DeltaSynch.model.AutomaticEnrollment;
import com.example.PhonaBankTool.DeltaSynch.repository.AutomaticEnrollmentRepo;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.dto.ClientDTO;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.service.ClientService;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto.request.AddClientSubscriptionRequest;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.service.SubscriptionService;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.UserDTO;
import com.example.PhonaBankTool.Util.SecurityUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.persistence.StoredProcedureQuery;
import jakarta.persistence.Tuple;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CustomerBulkProcessingService {

    private static final Logger log = LoggerFactory.getLogger(CustomerBulkProcessingService.class);

    // Constants
    private static final String PROCEDURE_NAME = "FONA_AUTO_PRO";
    private static final String ACTION_SUBSCRIBE = "S";
    private static final String ACTION_UNSUBSCRIBE = "U";
    private static final String CORPORATE_TYPE = "2";
    private static final Long FONA_SERVICE_ID = 0L;
    private static final int CHANNEL_ID = 6;
    private static final String SUCCESS_RESPONSE_CODE = "0000";

    // Operation Types
    private static final String OP_ADD_CLIENT = "Add Client";
    private static final String OP_ADD_SUBSCRIPTION = "Add Subscription";
    private static final String OP_CANCEL_SUBSCRIPTION = "Cancel Subscription";
    private static final String OP_ERROR = "ERROR";

    // Result Status
    private static final String STATUS_SUCCESS = "success";
    private static final String STATUS_FAILED = "failed";

    // SQL Queries
    private static final String SELECT_CLIENT_DATA_QUERY =
            "SELECT Cli, Cli_Name, Mobile, Home, Staff, Branch, DOB, Typ, Email, Action, u_id, u_name, dup_mob FROM fona_auto ";
    private static final String SELECT_SUBSCRIPTION_ID_QUERY =
            "SELECT SUBSCRIPTION_ID FROM MW_Client WHERE SUBSCRIPTION_ID >= ?start AND SUBSCRIPTION_ID <= ?end";
    private static final String IS_CLIENT_EXISTS_QUERY =
            "SELECT COUNT(CLIENTID) FROM MW_CLIENT WHERE CLIENTID = ?clientId";
    private static final String IS_FONA_SUBSCRIPTION_EXISTS =
            "SELECT SERVICE_ID FROM MW_SUBSCRIPTION where CLIENT_ID = ?clientId AND SERVICE_ID='0'";

    // Dependencies
    private final EntityManager entityManager;
    private final AutomaticEnrollmentRepo automaticEnrollmentRepo;
    private final ClientService clientService;
    private final SubscriptionService subscriptionService;
    private final SecurityUtil securityUtil;
    private final MWLogRepo mwLogRepo;
    private final QueryUtil queryUtil;
    private final SystemConfigRepo systemConfigRepo;

    // Configuration
    @Value("${bulktool.subscriptionidstep}")
    private Long subscriptionIdStep;

    @Value("${bulktool.maxsubscriptionid}")
    private Long maxSubscriptionId;

    public CustomerBulkProcessingService(
            EntityManager entityManager,
            AutomaticEnrollmentRepo automaticEnrollmentRepo,
            ClientService clientService,
            SubscriptionService subscriptionService,
            SecurityUtil securityUtil,
            MWLogRepo mwLogRepo,
            QueryUtil queryUtil, SystemConfigRepo systemConfigRepo) {
        this.entityManager = entityManager;
        this.automaticEnrollmentRepo = automaticEnrollmentRepo;
        this.clientService = clientService;
        this.subscriptionService = subscriptionService;
        this.securityUtil = securityUtil;
        this.mwLogRepo = mwLogRepo;
        this.queryUtil = queryUtil;
        this.systemConfigRepo = systemConfigRepo;
    }

    /**
     * Retrieves delta customers from the database after calling the stored procedure.
     */
    public List<DeltaCustomerDTO> getDeltaCustomers() {
        callFonaAutoProcedure();

        Query query = entityManager.createNativeQuery(SELECT_CLIENT_DATA_QUERY);
        List<Tuple> clients = query.getResultList();
        Map<String, DeltaCustomerDTO> customerDTOMap = new HashMap<>();

        if (!clients.isEmpty()) {
            for (Tuple client : clients) {
                DeltaCustomerDTO customerDTO = mapTupleToCustomerDTO(client);

                if (!customerDTOMap.containsKey(customerDTO.getCustomerID())) {
                    customerDTOMap.put(customerDTO.getCustomerID(), customerDTO);
                } else {
                    log.info("A Customer with this customer id: {} already exists", customerDTO.getCustomerID());
                }
            }
            log.info("Total customers in the fona_auto table: {}", customerDTOMap.size());
        }

        return new ArrayList<>(customerDTOMap.values());
    }

    /**
     * Migration flow:
     * <p>
     * ├─► Validate customer
     * │    └─► Skip if invalid
     * │
     * ├─► Check if customer exists
     * │
     * └─► Decision Tree:
     * ├─► Customer NOT exists
     * │   ├─► Action = 'S' (Subscribe)
     * │   │   ├─► Validate required fields
     * │   │   └─► ADD to addCustomers list
     * │   │
     * │   └─► Action = 'U' (Unsubscribe)
     * │       └─► LOG ERROR: Can't cancel non-existent
     * │
     * └─► Customer EXISTS
     * ├─► Set customer ID
     * ├─► Check subscription exists
     * │
     * ├─► Has Active Subscription = TRUE
     * │   ├─► Action = 'U' (Unsubscribe)
     * │   │   └─► ADD to disableSubscription list
     * │   │
     * │   └─► Action = 'S' (Subscribe)
     * │       └─► LOG ERROR: Already subscribed
     * │
     * └─► Has Active Subscription = FALSE
     * ├─► Action = 'S' (Subscribe)
     * │   └─► ADD to addSubscription list
     * │
     * └─► Action = 'U' (Unsubscribe)
     * └─► LOG ERROR: No subscription to cancel
     */
    public Map<String, List<DeltaCustomerDTO>> getValidDeltaDataToSync() {
        List<DeltaCustomerDTO> deltaCustomerDTOList = getDeltaCustomers();

        List<DeltaCustomerDTO> customersToSync = new ArrayList<>();
        List<DeltaCustomerDTO> subscriptionsToSync = new ArrayList<>();
        List<DeltaCustomerDTO> subscriptionsToCancel = new ArrayList<>();

        for (DeltaCustomerDTO customerDTO : deltaCustomerDTOList) {
            if (!isValidCustomer(customerDTO)) {
                continue;
            }

            String customerId = customerDTO.getCustomerID();
            String actionType = customerDTO.getAction();

            if (!isCustomerExist(customerId)) {
                handleNonExistentCustomer(customerDTO, actionType, customersToSync);
            } else {
                handleExistingCustomer(customerDTO, actionType, subscriptionsToSync, subscriptionsToCancel);
            }
        }

        return buildSyncDataMap(customersToSync, subscriptionsToSync, subscriptionsToCancel);
    }

    /**
     * Main synchronization method that processes all delta data.
     */
    public void syncDeltaDataToMW() {
        Map<String, List<DeltaCustomerDTO>> deltaData = getValidDeltaDataToSync();

        List<DeltaCustomerDTO> customersToSync = deltaData.get("customersToSync");
        List<DeltaCustomerDTO> subscriptionsToSync = deltaData.get("subscriptionsToSync");
        List<DeltaCustomerDTO> subscriptionsToCancel = deltaData.get("subscriptionsToCancel");

        if (!customersToSync.isEmpty()) {
            processNewCustomers(customersToSync);
        }

        if (!subscriptionsToSync.isEmpty()) {
            processNewSubscriptions(subscriptionsToSync);
        }

        if (!subscriptionsToCancel.isEmpty()) {
            processCancelledSubscriptions(subscriptionsToCancel);
        }
    }

    // ==================== Private Helper Methods ====================

    private DeltaCustomerDTO mapTupleToCustomerDTO(Tuple client) {
        DeltaCustomerDTO customerDTO = new DeltaCustomerDTO();
        customerDTO.setCustomerID(client.get("Cli", String.class));
        customerDTO.setName(client.get("Cli_Name", String.class));
        customerDTO.setMobileNum(client.get("Mobile", String.class));
        customerDTO.setTelephoneNum(client.get("Home", String.class));
        customerDTO.isStaff(client.get("Staff", String.class));
        customerDTO.setBranchCode(client.get("Branch", Integer.class));
        customerDTO.setBirthDate(client.get("DOB", Date.class));
        customerDTO.setType(client.get("Typ", String.class));
        customerDTO.setEmail(client.get("Email", String.class));
        customerDTO.setAction(client.get("Action", String.class));
        customerDTO.setUserID(client.get("u_id", String.class));
        customerDTO.setUserName(client.get("u_name", String.class));
        customerDTO.setDuplicatedMobile(client.get("dup_mob", String.class));
        return customerDTO;
    }

    private void handleNonExistentCustomer(
            DeltaCustomerDTO customerDTO,
            String actionType,
            List<DeltaCustomerDTO> customersToSync) {

        String customerId = customerDTO.getCustomerID();

        if (actionType.equalsIgnoreCase(ACTION_SUBSCRIBE)) {
            if (isCustomerValidToSync(customerDTO)) {
                customersToSync.add(customerDTO);
            } else {
                String errors = customerDTO.getFieldsError()
                        .replaceAll("null", "")
                        .replaceAll(",", " ");
                log.info("Can't add customer with invalid data {} for customer with id: {}", errors, customerId);
            }
        } else {
            log.info("Can't cancel subscription from customer that is not already subscribed. CustomerID: {}", customerId);
            logSynchronizationResult(OP_CANCEL_SUBSCRIPTION, customerDTO, STATUS_FAILED, "No Subscription Exist");
        }
    }

    private void handleExistingCustomer(
            DeltaCustomerDTO customerDTO,
            String actionType,
            List<DeltaCustomerDTO> subscriptionsToSync,
            List<DeltaCustomerDTO> subscriptionsToCancel) {

        String customerId = customerDTO.getCustomerID();
        boolean isFonaSubscriptionExist = isFonaSubscriptionExist(customerId);

        if (isFonaSubscriptionExist) {
            handleExistingCustomerWithSubscription(customerDTO, actionType, subscriptionsToCancel);
        } else {
            handleExistingCustomerWithoutSubscription(customerDTO, actionType, subscriptionsToSync);
        }
    }

    private void handleExistingCustomerWithSubscription(
            DeltaCustomerDTO customerDTO,
            String actionType,
            List<DeltaCustomerDTO> subscriptionsToCancel) {

        if (actionType.equals(ACTION_UNSUBSCRIBE)) {
            subscriptionsToCancel.add(customerDTO);
        } else {
            log.info("Can't subscribe to fona as the customer is already subscribed: {}", customerDTO.getCustomerID());
            logSynchronizationResult(OP_ADD_SUBSCRIPTION, customerDTO, STATUS_FAILED, "Subscription Already Exist");
        }
    }

    private void handleExistingCustomerWithoutSubscription(
            DeltaCustomerDTO customerDTO,
            String actionType,
            List<DeltaCustomerDTO> subscriptionsToSync) {

        if (actionType.equals(ACTION_SUBSCRIBE)) {
            subscriptionsToSync.add(customerDTO);
        } else {
            log.info("Can't cancel subscription from fona as the customer is not subscribed: {}", customerDTO.getCustomerID());
            logSynchronizationResult(OP_CANCEL_SUBSCRIPTION, customerDTO, STATUS_FAILED, "No Subscription Exist");
        }
    }

    private Map<String, List<DeltaCustomerDTO>> buildSyncDataMap(
            List<DeltaCustomerDTO> customersToSync,
            List<DeltaCustomerDTO> subscriptionsToSync,
            List<DeltaCustomerDTO> subscriptionsToCancel) {

        Map<String, List<DeltaCustomerDTO>> result = new ConcurrentHashMap<>();
        result.put("customersToSync", customersToSync);
        result.put("subscriptionsToSync", subscriptionsToSync);
        result.put("subscriptionsToCancel", subscriptionsToCancel);
        return result;
    }

    private void processNewCustomers(List<DeltaCustomerDTO> customersToSync) {
        List<Long> freeSubscriptionID = getFreeSubscriptionID(customersToSync);
        setCustomersSubscriptionID(freeSubscriptionID, customersToSync);
        saveNewCustomersToMW(customersToSync);
    }

    private void processNewSubscriptions(List<DeltaCustomerDTO> subscriptionsToSync) {
        saveNewSubscriptionToMW(subscriptionsToSync);
    }

    private void processCancelledSubscriptions(List<DeltaCustomerDTO> subscriptionsToCancel) {
        cancelSubscriptionsToCancel(subscriptionsToCancel);
    }

    private void saveNewCustomersToMW(List<DeltaCustomerDTO> customersToSync) {
        for (DeltaCustomerDTO customerDTO : customersToSync) {
            try {
                ClientDTO client = new ClientDTO(customerDTO);
                clientService.create(client);

                addFonaSubscription(client.getClientId());
                queryUtil.saveClientEmail(customerDTO.getEmail(), client.getId());
                queryUtil.checkMWDATE(customerDTO);

                dbLogging(OP_ADD_CLIENT, customerDTO);
                logSynchronizationResult(OP_ADD_CLIENT, customerDTO, STATUS_SUCCESS, "");
                logSynchronizationResult(OP_ADD_SUBSCRIPTION, customerDTO, STATUS_SUCCESS, "");
            } catch (Exception e) {
                logSynchronizationResult(OP_ADD_CLIENT, customerDTO, STATUS_FAILED, "Database Exception");
                logSynchronizationResult(OP_ADD_SUBSCRIPTION, customerDTO, STATUS_FAILED, "Database Exception");
            }
        }
    }

    private void saveNewSubscriptionToMW(List<DeltaCustomerDTO> subscriptionsToSync) {
        for (DeltaCustomerDTO customerDTO : subscriptionsToSync) {
            try {
                ClientDTO client = new ClientDTO(customerDTO);
                clientService.update(client);

                addFonaSubscription(client.getClientId());
                queryUtil.checkMWDATE(customerDTO);

                dbLogging(OP_ADD_SUBSCRIPTION, customerDTO);
                logSynchronizationResult(OP_ADD_SUBSCRIPTION, customerDTO, STATUS_SUCCESS, "");
            } catch (Exception e) {
                logSynchronizationResult(OP_ADD_SUBSCRIPTION, customerDTO, STATUS_FAILED, "Database Exception");
            }
        }
    }

    private void cancelSubscriptionsToCancel(List<DeltaCustomerDTO> subscriptionsToCancel) {
        for (DeltaCustomerDTO customerDTO : subscriptionsToCancel) {
            try {
                subscriptionService.deleteByClientId(customerDTO.getCustomerID());
                dbLogging(OP_CANCEL_SUBSCRIPTION, customerDTO);
                logSynchronizationResult(OP_CANCEL_SUBSCRIPTION, customerDTO, STATUS_SUCCESS, "");
                log.info("Customer canceled subscription successfully. Customer ID: {}", customerDTO.getCustomerID());
            } catch (Exception e) {
                dbLogging(OP_CANCEL_SUBSCRIPTION, customerDTO);
                logSynchronizationResult(OP_CANCEL_SUBSCRIPTION, customerDTO, STATUS_FAILED, "Database Exception");
                log.info("Failed to cancel subscription. Customer ID: {}", customerDTO.getCustomerID());
            }
        }
    }

    private void addFonaSubscription(String clientId) {
        AddClientSubscriptionRequest addSubscription = new AddClientSubscriptionRequest();
        addSubscription.setClientId(clientId);
        addSubscription.setServiceId(FONA_SERVICE_ID);
        subscriptionService.addClientSubscription(addSubscription);
    }

    private List<Long> getFreeSubscriptionID(List<DeltaCustomerDTO> customersToSync) {
        int segmentIndex = 0;
        List<Long> freeSubscriptionID = new ArrayList<>();

        while (freeSubscriptionID.size() <= customersToSync.size()) {
            log.info("Free records: {}, New customer size: {}", freeSubscriptionID.size(), customersToSync.size());
            Long startSubId = Long.parseLong(systemConfigRepo.getValueByKey("startSubscriptionId"));
            List<Long> freeRecords = getSegment(startSubId + subscriptionIdStep * segmentIndex);
            freeSubscriptionID.addAll(freeRecords);
            segmentIndex++;
        }

        return freeSubscriptionID;
    }

    private void setCustomersSubscriptionID(List<Long> freeSubscriptionIDs, List<DeltaCustomerDTO> customersToSync) {
        if (freeSubscriptionIDs.size() < customersToSync.size()) {
            log.info("Free records ({}) is less than new customers ({})",
                    freeSubscriptionIDs.size(), customersToSync.size());
        }

        for (int i = 0; i < customersToSync.size(); i++) {
            customersToSync.get(i).setSubscriptionID(freeSubscriptionIDs.get(i).toString());
        }

        Optional<SystemConfig> config = systemConfigRepo.findByKey("startSubscriptionId");
        if (config.isPresent()) {
            SystemConfig entity = config.get();
            entity.setValue(freeSubscriptionIDs.getLast().toString());
            entity.setUpdatedDate(LocalDateTime.now());
            systemConfigRepo.save(entity);
        }
    }

    public void callFonaAutoProcedure() {
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery(PROCEDURE_NAME);
        query.execute();
    }

    public List<Long> getSegment(Long start) {
        long end = start + subscriptionIdStep;
        log.info("Getting subscription IDs from start: {} to end: {}", start, end);

        if (start >= maxSubscriptionId) {
            log.info("Max records reached");
        }

        if (end > maxSubscriptionId) {
            end = maxSubscriptionId;
        }

        Set<Integer> existSubscriptionID = getExistingSubscriptionIds(start, end);
        return calculateFreeSubscriptionIds(start, end, existSubscriptionID);
    }

    private Set<Integer> getExistingSubscriptionIds(long start, long end) {
        Set<Integer> existSubscriptionID = new HashSet<>();

        Query query = entityManager.createNativeQuery(SELECT_SUBSCRIPTION_ID_QUERY);
        query.setParameter("start", start);
        query.setParameter("end", end);
        List<Object> subscriptions = query.getResultList();

        for (Object subscription : subscriptions) {
            Integer subId = Integer.parseInt(subscription.toString());
            existSubscriptionID.add(subId);
        }

        return existSubscriptionID;
    }

    private List<Long> calculateFreeSubscriptionIds(long start, long end, Set<Integer> existSubscriptionID) {
        List<Long> freeSubscriptionID = new ArrayList<>();

        for (long i = start; i < end; i++) {
            if (!existSubscriptionID.contains(i)) {
                freeSubscriptionID.add(i);
            }
        }

        return freeSubscriptionID;
    }

    public boolean isCustomerExist(String customerId) {
        Query query = entityManager.createNativeQuery(IS_CLIENT_EXISTS_QUERY);
        query.setParameter("clientId", customerId);
        String result = Objects.toString(query.getSingleResult(), "");

        if (!result.isEmpty()) {
            return Integer.parseInt(result) > 0;
        }
        return false;
    }

    public boolean isFonaSubscriptionExist(String customerId) {
        Query query = entityManager.createNativeQuery(IS_FONA_SUBSCRIPTION_EXISTS);
        query.setParameter("clientId", customerId);
        Object result = query.getSingleResult();

        if (result == null) {
            log.info("No subscription record for customer with CustomerID: {}", customerId);
            return false;
        } else {
            log.info("Customer is already subscribed with fona. CustomerID: {}", customerId);
            return true;
        }
    }

    private boolean isValidCustomer(DeltaCustomerDTO customer) {
        if (customer.getType().equals(CORPORATE_TYPE)) {
            logSynchronizationResult(OP_ERROR, customer, STATUS_FAILED, "Corporate User Detected");
            return false;
        }

        if (customer.getIsFieldsHaveErrors()) {
            if (customer.getFieldsError().contains("CustomerID")) {
                logSynchronizationResult(OP_ERROR, customer, STATUS_FAILED, "Wrong Customer ID");
                return false;
            }
            if (customer.getFieldsError().contains("Action")) {
                logSynchronizationResult(OP_ERROR, customer, STATUS_FAILED, "No Action");
                return false;
            }
        }

        return true;
    }

    private boolean isCustomerValidToSync(DeltaCustomerDTO customer) {
        if (customer.getIsFieldsHaveErrors()) {
            String fieldsError = customer.getFieldsError();
            if (fieldsError.contains("DOB") || fieldsError.contains("Staff") ||
                    fieldsError.contains("Name") || fieldsError.contains("BranchCode")) {
                logSynchronizationResult(OP_ADD_SUBSCRIPTION, customer, STATUS_FAILED, "Missing Data");
                return false;
            }
        }
        return true;
    }

    private void logSynchronizationResult(String action, DeltaCustomerDTO customer, String result, String reason) {
        String finalReason = determineFailureReason(action, customer, reason);

        AutomaticEnrollment enrollment = new AutomaticEnrollment();
        enrollment.setClientId(customer.getCustomerID());
        enrollment.setClient_Id(customer.getID());
        enrollment.setEnrollmentAction(action);
        enrollment.setEnrollmentStatus(result);
        enrollment.setEnrollmentDate(LocalDateTime.now());
        enrollment.setEnrollmentReason(finalReason);
        enrollment.setDeltaUserId(customer.getUserID());
        enrollment.setDeltaUserName(customer.getUserName());

        automaticEnrollmentRepo.save(enrollment);
    }

    private String determineFailureReason(String action, DeltaCustomerDTO customer, String reason) {
        if (customer.getIsFieldsHaveErrors() && !action.equals(OP_CANCEL_SUBSCRIPTION)) {
            String fieldsError = customer.getFieldsError();

            if (fieldsError.contains("Mobile")) {
                return "Invalid Mobile Number : " + getOrDefault(customer.getMobileNum(), "void");
            } else if (fieldsError.contains("duplicate")) {
                return "Duplicate Mobile Number : " + getOrDefault(customer.getDuplicatedMobile(), "void");
            }
        }
        return reason;
    }

    private String getOrDefault(String value, String defaultValue) {
        return value == null || value.isEmpty() ? defaultValue : value;
    }

    public void dbLogging(String action, DeltaCustomerDTO customer) {
        try {
            UserDTO currentUser = securityUtil.getCurrentUserDetails();
            String userId = currentUser.getUserId();

            MWLog entity = buildMWLogEntity(action, customer, userId);
            mwLogRepo.save(entity);
        } catch (Exception e) {
            log.info("Failed to insert into MW_LOG");
        }
    }

    private MWLog buildMWLogEntity(String action, DeltaCustomerDTO customer, String userId) {
        MWLog entity = new MWLog();
        entity.setUserId(userId);
        entity.setComment("");
        entity.setResponseCode(SUCCESS_RESPONSE_CODE);
        entity.setChannelId(CHANNEL_ID);
        entity.setLogDate(LocalDateTime.now());

        if (action.equals(OP_CANCEL_SUBSCRIPTION)) {
            entity.setFunctionId(305);
            entity.setInputs(buildCancelSubscriptionInput(customer, userId));
            entity.setOutputs("");
        } else {
            entity.setFunctionId(302);
            boolean isNewCustomer = action.equals(OP_ADD_CLIENT);
            entity.setInputs(buildAddCustomerInput(customer, userId, isNewCustomer));
            entity.setOutputs("New Customer=" + isNewCustomer);
        }

        return entity;
    }

    private String buildCancelSubscriptionInput(DeltaCustomerDTO customer, String userId) {
        return String.format(
                "Service ID = 0,Module = 3,Function Code = 305,Channel Code = 006,User ID = %s,Services = [{originalActiveStatus=true, lockStatus=false, serviceID=0, activeStatus=true, Cancelled=true}],Client ID = %s",
                userId, customer.getCustomerID()
        );
    }

    private String buildAddCustomerInput(DeltaCustomerDTO customer, String userId, boolean isNewCustomer) {
        StringBuilder input = new StringBuilder();
        input.append("Type = ").append(customer.getType());
        input.append(",Module = 3");
        input.append(",Use Case URL = /MW/AddCustomer.jsp");

        if (!isNewCustomer) {
            input.append(",AddedBeneficiarie = NULL");
        }

        input.append(",Telephone = ").append(customer.getTelephoneNum());
        input.append(",User ID = ").append(userId);

        if (!isNewCustomer) {
            input.append(",RemovedBeneficiarie = NULL");
        }

        input.append(",Beneficiaries = ").append(isNewCustomer ? "NULL" : "");
        input.append(",Birthdate = ").append(customer.getBirthDate());
        input.append(",Service ID = 0");
        input.append(",Function Code = 302");
        input.append(",Staff = ").append(customer.getIsStaff());
        input.append(",Channel Code = 006");
        input.append(",Use Case Code = Add Customer");
        input.append(",Mobile = ").append(customer.getMobileNum());
        input.append(",Emails = ").append(customer.getEmail());
        input.append(",Client ID = ").append(customer.getCustomerID());
        input.append(",Name = ").append(customer.getName());
        input.append(",Branch Code = ").append(customer.getBranchCode());

        return input.toString();
    }
}
