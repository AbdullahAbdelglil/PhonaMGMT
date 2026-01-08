package com.example.PhonaBankTool.Common;

import com.example.PhonaBankTool.DeltaSynch.dto.DeltaCustomerDTO;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class QueryUtil {
    private final EntityManager entityManager;

    public QueryUtil(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public List<String> getClientEmailByClientId(Long clientId) {
        var query = entityManager.createNativeQuery("SELECT EMAIL FROM MW_EMAIL WHERE CLIENT_ID= ?clientId");
        query.setParameter("clientId", clientId);
        return query.getResultList();
    }

    public String getPinStatusByClientId(Long clientId) {
        var query = entityManager.createNativeQuery("SELECT PIN_STATUS FROM MW_AUTOREGISTRATION WHERE CLIENT_ID= ?clientId");
        query.setParameter("clientId", clientId);
        try {
            return Objects.toString(query.getSingleResult());
        } catch (Exception e) {
            return null;
        }
    }

    public Boolean isClientHasSubscription(Long clientId) {
        var query = entityManager.createNativeQuery("SELECT COUNT(CLIENT_ID) FROM MW_SUBSCRIPTION WHERE CLIENT_ID= ?clientId AND STATUS = 1");
        query.setParameter("clientId", clientId);
        try {
            int numOfSubscriptions = Integer.parseInt(query.getSingleResult().toString());
            return numOfSubscriptions > 0;
        } catch (Exception e) {
            throw e;
        }
    }

    public void saveClientEmail(String email, Long clientId) {
        var query = entityManager.createNativeQuery("INSERT INTO MW_EMAIL (ID,EMAIL,CLIENT_ID) VALUES (mw_seq_email.NEXTVAL, ?email, ?clientId)");
        query.setParameter("email", email);
        query.setParameter("clientId", clientId);
        query.executeUpdate();
    }


    public boolean isClientHasDateRecord(String clientId) {
        var query = entityManager.createNativeQuery("SELECT COUNT(CLIENT_ID) FROM MW_DATE WHERE CLIENT_ID = ?clientId");
        query.setParameter("clientId", clientId);
        int emailsCount = Integer.parseInt(query.getSingleResult().toString());
        return emailsCount > 0;
    }

    public void checkMWDATE(DeltaCustomerDTO customerDTO) {
        Query query = null;
        if (isClientHasDateRecord(customerDTO.getID())) {
            query = entityManager.createNativeQuery("UPDATE MW_DATE SET EXPIRE_DATE=To_Date('0001/01/01 00:00:00','yyyy/mm/dd hh24:mi:ss') WHERE CLIENT_ID=?clientId");
        } else {
            query = entityManager.createNativeQuery("INSERT INTO MW_DATE (ID,EXPIRE_DATE,CLIENT_ID) VALUES (mw_seq_date.NEXTVAL,To_Date('0001/01/01 00:00:00','yyyy/mm/dd hh24:mi:ss'),?clientId)");
        }
        query.setParameter("clientId", customerDTO.getID());
        query.executeUpdate();
    }
}
