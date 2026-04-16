package com.crm.entity;

import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "organizations")
@Getter
@Setter
public class Organization {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String organizationName;
	private String contact;
	private Double creditLimit;
	private String code;
	private String address;

	private String country;
	private String state;
	private String city;

	private String paymentMode;
	private String currency;

	private String source;
	private String marketingPerson;
	private String turnAroundTime;

	@OneToMany(mappedBy = "organization", cascade = CascadeType.ALL)
	private List<OrganizationUser> users;
}