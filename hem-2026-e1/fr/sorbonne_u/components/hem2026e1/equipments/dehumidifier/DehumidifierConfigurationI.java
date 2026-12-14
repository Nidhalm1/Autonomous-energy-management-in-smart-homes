package fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier;

import fr.sorbonne_u.alasca.physical_data.Measure;
import fr.sorbonne_u.alasca.physical_data.MeasurementUnit;
import fr.sorbonne_u.exceptions.AssertionChecking;

public interface DehumidifierConfigurationI
{
	/** measurement unit for relative humidity (%RH, stored as RAW). */
	public static final MeasurementUnit	HUMIDITY_UNIT = MeasurementUnit.RAW;

	/** minimal target relative humidity (%RH). */
	public static final Measure<Double>	MIN_TARGET_HUMIDITY =
											new Measure<>(30.0, HUMIDITY_UNIT);
	/** maximal target relative humidity (%RH). */
	public static final Measure<Double>	MAX_TARGET_HUMIDITY =
											new Measure<>(70.0, HUMIDITY_UNIT);

	/** measurement unit for electric power. */
	public static final MeasurementUnit	POWER_UNIT = MeasurementUnit.WATTS;
	/** measurement unit for voltage. */
	public static final MeasurementUnit	TENSION_UNIT = MeasurementUnit.VOLTS;

	/** power level when on (standby/fan) but not actively dehumidifying. */
	public static final Measure<Double>	NOT_DEHUMIDIFYING_POWER =
											new Measure<>(10.0, POWER_UNIT);
	/** maximal power level when actively dehumidifying (660 W = 3 A at 220 V). */
	public static final Measure<Double>	MAX_POWER_LEVEL =
											new Measure<>(660.0, POWER_UNIT);
	/** operating voltage (must match ElectricMeter.TENSION = 220 V). */
	public static final Measure<Double>	TENSION =
											new Measure<>(220.0, TENSION_UNIT);

	public static boolean	staticInvariants()
	{
		boolean ret = true;
		ret &= AssertionChecking.checkStaticInvariant(
				HUMIDITY_UNIT != null,
				DehumidifierConfigurationI.class,
				"HUMIDITY_UNIT != null");
		ret &= AssertionChecking.checkStaticInvariant(
				MIN_TARGET_HUMIDITY != null &&
					MIN_TARGET_HUMIDITY.getMeasurementUnit().equals(HUMIDITY_UNIT) &&
					MIN_TARGET_HUMIDITY.getData() >= 0.0,
				DehumidifierConfigurationI.class,
				"MIN_TARGET_HUMIDITY valid");
		ret &= AssertionChecking.checkStaticInvariant(
				MAX_TARGET_HUMIDITY != null &&
					MAX_TARGET_HUMIDITY.getMeasurementUnit().equals(HUMIDITY_UNIT) &&
					MAX_TARGET_HUMIDITY.getData() <= 100.0 &&
					MIN_TARGET_HUMIDITY.getData() < MAX_TARGET_HUMIDITY.getData(),
				DehumidifierConfigurationI.class,
				"MAX_TARGET_HUMIDITY valid");
		ret &= AssertionChecking.checkStaticInvariant(
				POWER_UNIT != null && TENSION_UNIT != null,
				DehumidifierConfigurationI.class,
				"POWER_UNIT != null && TENSION_UNIT != null");
		ret &= AssertionChecking.checkStaticInvariant(
				NOT_DEHUMIDIFYING_POWER != null &&
					NOT_DEHUMIDIFYING_POWER.getMeasurementUnit().equals(POWER_UNIT) &&
					NOT_DEHUMIDIFYING_POWER.getData() >= 0.0,
				DehumidifierConfigurationI.class,
				"NOT_DEHUMIDIFYING_POWER valid");
		ret &= AssertionChecking.checkStaticInvariant(
				MAX_POWER_LEVEL != null &&
					MAX_POWER_LEVEL.getMeasurementUnit().equals(POWER_UNIT) &&
					MAX_POWER_LEVEL.getData() > NOT_DEHUMIDIFYING_POWER.getData(),
				DehumidifierConfigurationI.class,
				"MAX_POWER_LEVEL > NOT_DEHUMIDIFYING_POWER");
		ret &= AssertionChecking.checkStaticInvariant(
				TENSION != null &&
					TENSION.getMeasurementUnit().equals(TENSION_UNIT) &&
					TENSION.getData() == 220.0,
				DehumidifierConfigurationI.class,
				"TENSION == 220.0 V");
		return ret;
	}
}
