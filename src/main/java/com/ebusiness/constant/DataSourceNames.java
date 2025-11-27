package com.ebusiness.constant;

public interface DataSourceNames {
	// 目前暂时只用到了从库
	// @Deprecated
	// String CDS_MYSQL= "cds-mysql";
	@Deprecated
	String CDS_SLAVE_MYSQL= "cds-slave-mysql";

	// String CEM_MASTER_MYSQL = "cem-master-mysql";
	String CEM_SLAVE_MYSQL = "cem-slave-mysql";

	String PAYMENT_MYSQL= "payment-mysql";
	String MERCHANT_MYSQL= "merchant-mysql";


	String STATISTICAL_ANALYSIS_DUCK = "statistical-analysis-duck";
}

