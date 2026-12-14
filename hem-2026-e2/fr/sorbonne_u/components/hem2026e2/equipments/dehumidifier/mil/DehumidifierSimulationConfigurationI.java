package fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil;

import java.util.concurrent.TimeUnit;
import fr.sorbonne_u.alasca.physical_data.Measure;
import fr.sorbonne_u.alasca.physical_data.MeasurementUnit;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.DehumidifierConfigurationI;
import fr.sorbonne_u.components.hem2026e1.equipments.meter.ElectricMeter;
import fr.sorbonne_u.components.hem2026e1.equipments.meter.ElectricMeterConfigurationI;
import fr.sorbonne_u.components.hem2026e1.equipments.meter.ElectricMeterImplementationI;
import fr.sorbonne_u.devs_simulation.utils.AssertionChecking;

public interface DehumidifierSimulationConfigurationI
{
	public static final TimeUnit TIME_UNIT = TimeUnit.HOURS;

	public static boolean staticInvariants()
	{
		boolean ret = true;
		ret &= ElectricMeterImplementationI.staticInvariants();
		ret &= DehumidifierConfigurationI.staticInvariants();
		ret &= AssertionChecking.checkStaticInvariant(
				MeasurementUnit.AMPERES.equals(ElectricMeterConfigurationI.POWER_UNIT),
				DehumidifierSimulationConfigurationI.class,
				"ElectricMeter POWER_UNIT is AMPERES");
		ret &= AssertionChecking.checkStaticInvariant(
				(new Measure<Double>(220.0, ElectricMeterConfigurationI.TENSION_UNIT))
					.equals(ElectricMeter.TENSION),
				DehumidifierSimulationConfigurationI.class,
				"ElectricMeter.TENSION == 220.0 V");
		ret &= AssertionChecking.checkStaticInvariant(
				MeasurementUnit.WATTS.equals(DehumidifierConfigurationI.POWER_UNIT),
				DehumidifierSimulationConfigurationI.class,
				"Dehumidifier POWER_UNIT is WATTS");
		ret &= AssertionChecking.checkStaticInvariant(
				ElectricMeter.TENSION.equals(DehumidifierConfigurationI.TENSION),
				DehumidifierSimulationConfigurationI.class,
				"ElectricMeter.TENSION equals Dehumidifier.TENSION");
		ret &= AssertionChecking.checkStaticInvariant(
				TIME_UNIT != null,
				DehumidifierSimulationConfigurationI.class,
				"TIME_UNIT != null");
		return ret;
	}
}
