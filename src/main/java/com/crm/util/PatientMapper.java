package com.crm.util;

import java.time.LocalDate;

import com.crm.dto.PatientRequest;
import com.crm.dto.PatientResponse;
import com.crm.entity.Insurance;
import com.crm.entity.Organization;
import com.crm.entity.Patient;
import com.crm.enums.PatientStatus;

public class PatientMapper {

    // ✅ ENTITY
	public static Patient toEntity(PatientRequest req, Organization org, Insurance ins) {

	    Patient p = new Patient();

	    p.setTitle(req.getTitle());
	    p.setPatientName(req.getPatientName());
	    p.setGender(req.getGender());

	    p.setMobileCountryCode(req.getMobileCountryCode());
	    p.setMobileNumber(req.getMobileNumber());

	    p.setAddress(req.getAddress());

	    p.setCountry(req.getCountry());
	    p.setState(req.getState());
	    p.setCity(req.getCity());

	    p.setEmail(req.getEmail());

	    p.setNationalIdNumber(req.getNationalIdNumber());
	    p.setPassportNumber(req.getPassportNumber());

	    p.setCurrency(req.getCurrency());
	    p.setProposalId(req.getProposalId());

	    // ✅ ADD THIS BLOCK 🔥
	    if (req.getDob() != null && !req.getDob().isEmpty()) {
	        p.setDob(LocalDate.parse(req.getDob()));
	    }
	    p.setAge(req.getAge());
	    p.setAgeType(req.getAgeType());

	    p.setOrganization(org);
	    p.setInsurance(ins);
	    p.setStatus(PatientStatus.ACTIVE);

	    return p;
	}

    // ✅ RESPONSE (🔥 THIS WAS MISSING)
    public static PatientResponse toResponse(Patient p) {

        return PatientResponse.builder()
                .id(p.getId())
                .title(p.getTitle())
                .patientName(p.getPatientName())
                .gender(p.getGender())

                .mobileCountryCode(p.getMobileCountryCode())
                .mobileNumber(p.getMobileNumber())

                .email(p.getEmail())

                .dob(p.getDob() != null ? p.getDob().toString() : null)
                .age(p.getAge())
                .ageType(p.getAgeType())

                .address(p.getAddress())

                .country(p.getCountry())
                .state(p.getState())
                .city(p.getCity())

                .nationalIdNumber(p.getNationalIdNumber())
                .passportNumber(p.getPassportNumber())

                .currency(p.getCurrency())
                .proposalId(p.getProposalId())

                // 🔗 Organization
                .organizationId(
                        p.getOrganization() != null ? p.getOrganization().getId() : null
                )
                .organizationName(
                        p.getOrganization() != null ? p.getOrganization().getOrganizationName() : null
                )

                // 🔗 Insurance
                .insuranceId(
                        p.getInsurance() != null ? p.getInsurance().getId() : null
                )
                .insuranceName(
                        p.getInsurance() != null ? p.getInsurance().getInsuranceName() : null
                )
                .lmNo(String.format("HNC%03d", p.getId()))
                .status(
                    p.getStatus() != null
                        ? p.getStatus().name()
                        : PatientStatus.ACTIVE.name()
                )

                .build();
    }
}