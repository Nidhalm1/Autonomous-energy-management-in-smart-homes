package fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.connections;

import fr.sorbonne_u.alasca.physical_data.Measure;
import fr.sorbonne_u.alasca.physical_data.TimedMeasure;
import fr.sorbonne_u.components.connectors.AbstractConnector;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.DehumidifierUserCI;

public class DehumidifierUserConnector
extends		AbstractConnector
implements	DehumidifierUserCI
{
	@Override
	public boolean on() throws Exception
	{
		return ((DehumidifierUserCI) this.offering).on();
	}

	@Override
	public void switchOn() throws Exception
	{
		((DehumidifierUserCI) this.offering).switchOn();
	}

	@Override
	public void switchOff() throws Exception
	{
		((DehumidifierUserCI) this.offering).switchOff();
	}

	@Override
	public void setTargetHumidity(Measure<Double> target) throws Exception
	{
		((DehumidifierUserCI) this.offering).setTargetHumidity(target);
	}

	@Override
	public TimedMeasure<Double> getTargetHumidity() throws Exception
	{
		return ((DehumidifierUserCI) this.offering).getTargetHumidity();
	}

	@Override
	public TimedMeasure<Double> getCurrentHumidity() throws Exception
	{
		return ((DehumidifierUserCI) this.offering).getCurrentHumidity();
	}

	@Override
	public Measure<Double> getMaxPowerLevel() throws Exception
	{
		return ((DehumidifierUserCI) this.offering).getMaxPowerLevel();
	}

	@Override
	public TimedMeasure<Double> getCurrentPowerLevel() throws Exception
	{
		return ((DehumidifierUserCI) this.offering).getCurrentPowerLevel();
	}

	@Override
	public void setCurrentPowerLevel(Measure<Double> powerLevel) throws Exception
	{
		((DehumidifierUserCI) this.offering).setCurrentPowerLevel(powerLevel);
	}
}
