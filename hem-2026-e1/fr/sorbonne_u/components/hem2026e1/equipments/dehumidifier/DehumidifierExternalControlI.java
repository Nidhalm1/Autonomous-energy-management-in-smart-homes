package fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier;

import fr.sorbonne_u.alasca.physical_data.Measure;
import fr.sorbonne_u.alasca.physical_data.TimedMeasure;
import fr.sorbonne_u.exceptions.AssertionChecking;
import fr.sorbonne_u.exceptions.PreconditionException;

public interface DehumidifierExternalControlI
extends		DehumidifierStateI
{
	public static boolean	staticInvariants()
	{
		return DehumidifierStateI.staticInvariants();
	}

	public static boolean	invariants(DehumidifierExternalControlI instance)
	{
		assert instance != null : new PreconditionException("instance != null");
		boolean ret = staticInvariants();
		ret &= AssertionChecking.checkInvariant(
				!instance.on() || instance.getCurrentPowerLevel().getData() <=
									instance.getMaxPowerLevel().getData(),
				DehumidifierExternalControlI.class, instance,
				"!on() || getCurrentPowerLevel().getData() <= getMaxPowerLevel().getData()");
		return ret;
	}

	public Measure<Double>		getMaxPowerLevel();
	public TimedMeasure<Double>	getCurrentPowerLevel();
	public void					setCurrentPowerLevel(Measure<Double> powerLevel);
}
