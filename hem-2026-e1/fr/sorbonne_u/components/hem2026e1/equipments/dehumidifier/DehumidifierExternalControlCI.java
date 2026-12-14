package fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier;

import fr.sorbonne_u.alasca.physical_data.Measure;
import fr.sorbonne_u.alasca.physical_data.TimedMeasure;
import fr.sorbonne_u.components.interfaces.OfferedCI;
import fr.sorbonne_u.components.interfaces.RequiredCI;

public interface DehumidifierExternalControlCI
extends		RequiredCI,
			OfferedCI,
			DehumidifierConfigurationI
{
	public boolean				on() throws Exception;
	public TimedMeasure<Double>	getTargetHumidity() throws Exception;
	public TimedMeasure<Double>	getCurrentHumidity() throws Exception;
	public Measure<Double>		getMaxPowerLevel() throws Exception;
	public TimedMeasure<Double>	getCurrentPowerLevel() throws Exception;
	public void					setCurrentPowerLevel(Measure<Double> powerLevel)
								throws Exception;
}
