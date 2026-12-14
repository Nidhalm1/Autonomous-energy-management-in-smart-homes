package fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.connections;

import fr.sorbonne_u.alasca.physical_data.Measure;
import fr.sorbonne_u.alasca.physical_data.TimedMeasure;
import fr.sorbonne_u.components.ComponentI;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.DehumidifierUserCI;
import fr.sorbonne_u.components.ports.AbstractOutboundPort;

public class DehumidifierUserOutboundPort
extends		AbstractOutboundPort
implements	DehumidifierUserCI
{
	private static final long serialVersionUID = 1L;

	public DehumidifierUserOutboundPort(ComponentI owner) throws Exception
	{
		super(DehumidifierUserCI.class, owner);
	}

	public DehumidifierUserOutboundPort(String uri, ComponentI owner) throws Exception
	{
		super(uri, DehumidifierUserCI.class, owner);
	}

	@Override
	public boolean on() throws Exception
	{
		return ((DehumidifierUserCI) this.getConnector()).on();
	}

	@Override
	public void switchOn() throws Exception
	{
		((DehumidifierUserCI) this.getConnector()).switchOn();
	}

	@Override
	public void switchOff() throws Exception
	{
		((DehumidifierUserCI) this.getConnector()).switchOff();
	}

	@Override
	public void setTargetHumidity(Measure<Double> target) throws Exception
	{
		((DehumidifierUserCI) this.getConnector()).setTargetHumidity(target);
	}

	@Override
	public TimedMeasure<Double> getTargetHumidity() throws Exception
	{
		return ((DehumidifierUserCI) this.getConnector()).getTargetHumidity();
	}

	@Override
	public TimedMeasure<Double> getCurrentHumidity() throws Exception
	{
		return ((DehumidifierUserCI) this.getConnector()).getCurrentHumidity();
	}

	@Override
	public Measure<Double> getMaxPowerLevel() throws Exception
	{
		return ((DehumidifierUserCI) this.getConnector()).getMaxPowerLevel();
	}

	@Override
	public TimedMeasure<Double> getCurrentPowerLevel() throws Exception
	{
		return ((DehumidifierUserCI) this.getConnector()).getCurrentPowerLevel();
	}

	@Override
	public void setCurrentPowerLevel(Measure<Double> powerLevel) throws Exception
	{
		((DehumidifierUserCI) this.getConnector()).setCurrentPowerLevel(powerLevel);
	}
}
