package fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.connections;

import fr.sorbonne_u.alasca.physical_data.Measure;
import fr.sorbonne_u.alasca.physical_data.TimedMeasure;
import fr.sorbonne_u.components.ComponentI;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.DehumidifierExternalControlCI;
import fr.sorbonne_u.components.ports.AbstractOutboundPort;

public class DehumidifierExternalControlOutboundPort
extends		AbstractOutboundPort
implements	DehumidifierExternalControlCI
{
	private static final long serialVersionUID = 1L;

	public DehumidifierExternalControlOutboundPort(ComponentI owner) throws Exception
	{
		super(DehumidifierExternalControlCI.class, owner);
	}

	public DehumidifierExternalControlOutboundPort(String uri, ComponentI owner) throws Exception
	{
		super(uri, DehumidifierExternalControlCI.class, owner);
	}

	@Override
	public boolean on() throws Exception
	{
		return ((DehumidifierExternalControlCI) this.getConnector()).on();
	}

	@Override
	public TimedMeasure<Double> getTargetHumidity() throws Exception
	{
		return ((DehumidifierExternalControlCI) this.getConnector()).getTargetHumidity();
	}

	@Override
	public TimedMeasure<Double> getCurrentHumidity() throws Exception
	{
		return ((DehumidifierExternalControlCI) this.getConnector()).getCurrentHumidity();
	}

	@Override
	public Measure<Double> getMaxPowerLevel() throws Exception
	{
		return ((DehumidifierExternalControlCI) this.getConnector()).getMaxPowerLevel();
	}

	@Override
	public TimedMeasure<Double> getCurrentPowerLevel() throws Exception
	{
		return ((DehumidifierExternalControlCI) this.getConnector()).getCurrentPowerLevel();
	}

	@Override
	public void setCurrentPowerLevel(Measure<Double> powerLevel) throws Exception
	{
		((DehumidifierExternalControlCI) this.getConnector()).setCurrentPowerLevel(powerLevel);
	}
}
