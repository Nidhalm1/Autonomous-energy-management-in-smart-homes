package fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier;

import fr.sorbonne_u.alasca.physical_data.Measure;
import fr.sorbonne_u.exceptions.PreconditionException;

public interface DehumidifierUserI
extends		DehumidifierExternalControlI
{
	public static boolean	invariants(DehumidifierUserI instance)
	{
		assert instance != null : new PreconditionException("instance != null");
		return DehumidifierExternalControlI.invariants(instance);
	}

	public void	switchOn();
	public void	switchOff();
	public void	setTargetHumidity(Measure<Double> target);
}
