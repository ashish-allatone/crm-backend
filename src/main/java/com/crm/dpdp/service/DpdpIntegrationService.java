package com.crm.dpdp.service;

import com.crm.dto.DpdpConsentRequest;
import com.crm.dto.DpdpPrivacyNoticeResponse;

public interface DpdpIntegrationService {

    DpdpPrivacyNoticeResponse getLatestPrivacyNotice();

    void saveConsent(DpdpConsentRequest request);

}
