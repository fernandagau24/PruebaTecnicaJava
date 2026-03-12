package com.pruebatecnica.btgpactual;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class BtgpactualApplicationTests {

	@Test
	void should_loadMainClass_when_applicationStarts() {
		assertDoesNotThrow(() -> BtgpactualApplication.class.getDeclaredConstructor().newInstance());
	}

}
