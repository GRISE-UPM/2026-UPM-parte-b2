package es.upm.grise.cruiseControl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import es.upm.grise.cruiseControl.exceptions.CannotSetSpeedLimitException;
import es.upm.grise.cruiseControl.exceptions.IncorrectSpeedLimitException;
import es.upm.grise.cruiseControl.exceptions.IncorrectSpeedSetException;
import es.upm.grise.cruiseControl.exceptions.SpeedSetAboveSpeedLimitException;

class CruiseControlTest {

	@Test
	void startsDisabledWithoutSpeedSetOrSpeedLimit() {
		CruiseControl cruiseControl = new CruiseControl(() -> 0);

		assertFalse(cruiseControl.isEnabled());
		assertNull(cruiseControl.getSpeedSet());
		assertNull(cruiseControl.getSpeedLimit());
	}

	@Test
	void settingPositiveSpeedEnablesCruiseControl() throws Exception {
		CruiseControl cruiseControl = new CruiseControl(() -> 0);

		cruiseControl.setSpeedSet(80);

		assertTrue(cruiseControl.isEnabled());
		assertEquals(80, cruiseControl.getSpeedSet());
	}

	@Test
	void rejectsZeroAndNegativeSpeedSet() {
		CruiseControl cruiseControl = new CruiseControl(() -> 0);

		assertThrows(IncorrectSpeedSetException.class, () -> cruiseControl.setSpeedSet(0));
		assertThrows(IncorrectSpeedSetException.class, () -> cruiseControl.setSpeedSet(-1));
		assertFalse(cruiseControl.isEnabled());
		assertNull(cruiseControl.getSpeedSet());
	}

	@Test
	void settingPositiveSpeedLimitKeepsCruiseControlDisabled() throws Exception {
		CruiseControl cruiseControl = new CruiseControl(() -> 0);

		cruiseControl.setSpeedLimit(120);

		assertEquals(120, cruiseControl.getSpeedLimit());
		assertNull(cruiseControl.getSpeedSet());
		assertFalse(cruiseControl.isEnabled());
	}

	@Test
	void rejectsZeroAndNegativeSpeedLimit() {
		CruiseControl cruiseControl = new CruiseControl(() -> 0);

		assertThrows(IncorrectSpeedLimitException.class, () -> cruiseControl.setSpeedLimit(0));
		assertThrows(IncorrectSpeedLimitException.class, () -> cruiseControl.setSpeedLimit(-1));
		assertNull(cruiseControl.getSpeedLimit());
	}

	@Test
	void allowsSpeedSetEqualToSpeedLimit() throws Exception {
		CruiseControl cruiseControl = new CruiseControl(() -> 0);
		cruiseControl.setSpeedLimit(100);

		cruiseControl.setSpeedSet(100);

		assertTrue(cruiseControl.isEnabled());
		assertEquals(100, cruiseControl.getSpeedSet());
	}

	@Test
	void rejectsSpeedSetAboveSpeedLimitWithoutChangingState() throws Exception {
		CruiseControl cruiseControl = new CruiseControl(() -> 0);
		cruiseControl.setSpeedLimit(100);

		assertThrows(SpeedSetAboveSpeedLimitException.class, () -> cruiseControl.setSpeedSet(101));

		assertFalse(cruiseControl.isEnabled());
		assertNull(cruiseControl.getSpeedSet());
		assertEquals(100, cruiseControl.getSpeedLimit());
	}

	@Test
	void cannotSetSpeedLimitAfterSettingSpeed() throws Exception {
		CruiseControl cruiseControl = new CruiseControl(() -> 0);
		cruiseControl.setSpeedSet(80);

		assertThrows(CannotSetSpeedLimitException.class, () -> cruiseControl.setSpeedLimit(100));

		assertTrue(cruiseControl.isEnabled());
		assertEquals(80, cruiseControl.getSpeedSet());
		assertNull(cruiseControl.getSpeedLimit());
	}

	@Test
	void disablingClearsSpeedSetButKeepsSpeedLimit() throws Exception {
		CruiseControl cruiseControl = new CruiseControl(() -> 0);
		cruiseControl.setSpeedLimit(100);
		cruiseControl.setSpeedSet(80);

		cruiseControl.disable();

		assertFalse(cruiseControl.isEnabled());
		assertNull(cruiseControl.getSpeedSet());
		assertEquals(100, cruiseControl.getSpeedLimit());
	}
}
