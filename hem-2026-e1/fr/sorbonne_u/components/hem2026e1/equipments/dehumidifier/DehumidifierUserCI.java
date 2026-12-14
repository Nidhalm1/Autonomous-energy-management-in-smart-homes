package fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier;

import fr.sorbonne_u.alasca.physical_data.Measure;
import fr.sorbonne_u.components.interfaces.OfferedCI;
import fr.sorbonne_u.components.interfaces.RequiredCI;

public interface DehumidifierUserCI
extends		OfferedCI,
			RequiredCI,
			DehumidifierExternalControlCI
{
	public void	switchOn() throws Exception;
	public void	switchOff() throws Exception;
	public void	setTargetHumidity(Measure<Double> target) throws Exception;
}
