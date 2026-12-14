package fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.connections;

import fr.sorbonne_u.alasca.physical_data.TimedMeasure;
import fr.sorbonne_u.components.ComponentI;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.DehumidifierInternalControlCI;
import fr.sorbonne_u.components.ports.AbstractOutboundPort;

public class DehumidifierInternalControlOutboundPort
extends		AbstractOutboundPort
implements	DehumidifierInternalControlCI
{
	private static final long serialVersionUID = 1L;

	public DehumidifierInternalControlOutboundPort(ComponentI owner) throws Exception
	{
		super(DehumidifierInternalControlCI.class, owner);
	}

	public DehumidifierInternalControlOutboundPort(String uri, ComponentI owner) throws Exception
	{
		super(uri, DehumidifierInternalControlCI.class, owner);
	}

	@Override
	public boolean on() throws Exception
	{
		return ((DehumidifierInternalControlCI) this.getConnector()).on();
	}

	@Override
	public boolean dehumidifying() throws Exception
	{
		return ((DehumidifierInternalControlCI) this.getConnector()).dehumidifying();
	}

	@Override
	public TimedMeasure<Double> getTargetHumidity() throws Exception
	{
		return ((DehumidifierInternalControlCI) this.getConnector()).getTargetHumidity();
	}

	@Override
	public TimedMeasure<Double> getCurrentHumidity() throws Exception
	{
		return ((DehumidifierInternalControlCI) this.getConnector()).getCurrentHumidity();
	}

	@Override
	public void startDehumidifying() throws Exception
	{
		((DehumidifierInternalControlCI) this.getConnector()).startDehumidifying();
	}

	@Override
	public void stopDehumidifying() throws Exception
	{
		((DehumidifierInternalControlCI) this.getConnector()).stopDehumidifying();
	}
}
