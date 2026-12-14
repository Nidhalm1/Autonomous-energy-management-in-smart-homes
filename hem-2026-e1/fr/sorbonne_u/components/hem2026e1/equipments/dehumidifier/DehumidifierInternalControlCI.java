package fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier;

import fr.sorbonne_u.alasca.physical_data.TimedMeasure;
import fr.sorbonne_u.components.interfaces.OfferedCI;
import fr.sorbonne_u.components.interfaces.RequiredCI;

public interface DehumidifierInternalControlCI
extends		OfferedCI,
			RequiredCI,
			DehumidifierConfigurationI
{
	public boolean				on() throws Exception;
	public TimedMeasure<Double>	getTargetHumidity() throws Exception;
	public TimedMeasure<Double>	getCurrentHumidity() throws Exception;
	public boolean				dehumidifying() throws Exception;
	public void					startDehumidifying() throws Exception;
	public void					stopDehumidifying() throws Exception;
}
