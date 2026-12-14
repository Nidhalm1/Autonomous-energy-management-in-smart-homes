package fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier;

import fr.sorbonne_u.alasca.physical_data.TimedMeasure;
import fr.sorbonne_u.exceptions.PreconditionException;

public interface DehumidifierStateI
extends		DehumidifierConfigurationI
{
	public static boolean	staticInvariants()
	{
		return DehumidifierConfigurationI.staticInvariants();
	}

	public static boolean	invariants(DehumidifierStateI instance)
	{
		assert instance != null : new PreconditionException("instance != null");
		return staticInvariants();
	}

	public boolean				on();
	public TimedMeasure<Double>	getTargetHumidity();
	public TimedMeasure<Double>	getCurrentHumidity();
}
