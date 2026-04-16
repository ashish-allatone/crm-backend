package com.crm.util;

import com.crm.dto.*;
import com.crm.entity.*;

public class TestMapper {

	public static Test toEntity(TestRequest req, Organization org) {

		Test t = new Test();

		t.setTestName(req.getTestName());
		t.setShortName(req.getShortName());
		t.setTestCode(req.getTestCode());
		t.setProfileTest(req.getProfileTest());
		t.setTestType(req.getTestType());
		t.setSampleType(req.getSampleType());
		t.setTestCategory(req.getTestCategory());
		t.setDescription(req.getDescription());
		t.setOrganization(org);

		return t;
	}

	public static TestResponse toResponse(Test t) {

		return TestResponse.builder().id(t.getId())
				.organizationId(t.getOrganization() != null ? t.getOrganization().getId() : null)
				.organizationName(t.getOrganization() != null ? t.getOrganization().getOrganizationName() : "All")
				.testName(t.getTestName()).shortName(t.getShortName()).testCode(t.getTestCode())
				.profileTest(t.getProfileTest()).testType(t.getTestType()).sampleType(t.getSampleType())
				.testCategory(t.getTestCategory()).description(t.getDescription()).build();
	}
}