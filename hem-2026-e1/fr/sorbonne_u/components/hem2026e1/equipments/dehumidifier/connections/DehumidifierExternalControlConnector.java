package fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.connections;

import fr.sorbonne_u.alasca.physical_data.Measure;
import fr.sorbonne_u.alasca.physical_data.TimedMeasure;
import fr.sorbonne_u.components.connectors.AbstractConnector;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.DehumidifierExternalControlCI;

public class DehumidifierExternalControlConnector
extends		AbstractConnector
implements	DehumidifierExternalControlCI
{
	@Override
	public boolean on() throws Exception
	{
		return ((DehumidifierExternalControlCI) this.offering).on();
	}

	@Override
	public TimedMeasure<Double> getTargetHumidity() throws Exception
	{
		return ((DehumidifierExternalControlCI) this.offering).getTargetHumidity();
	}

	@Override
	public TimedMeasure<Double> getCurrentHumidity() throws Exception
	{
		return ((DehumidifierExternalControlCI) this.offering).getCurrentHumidity();
	}

	@Override
	public Measure<Double> getMaxPowerLevel() throws Exception
	{
		return ((DehumidifierExternalControlCI) this.offering).getMaxPowerLevel();
	}

	@Override
	public TimedMeasure<Double> getCurrentPowerLevel() throws Exception
	{
		return ((DehumidifierExternalControlCI) this.offering).getCurrentPowerLevel();
	}

	@Override
	public void setCurrentPowerLevel(Measure<Double> powerLevel) throws Exception
	{
		((DehumidifierExternalControlCI) this.offering).setCurrentPowerLevel(powerLevel);
	}
}
