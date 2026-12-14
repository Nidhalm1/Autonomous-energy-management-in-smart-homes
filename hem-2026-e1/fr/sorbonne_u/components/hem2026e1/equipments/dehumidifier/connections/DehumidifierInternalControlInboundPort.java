package fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.connections;

import fr.sorbonne_u.alasca.physical_data.TimedMeasure;
import fr.sorbonne_u.components.ComponentI;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.DehumidifierInternalControlCI;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.DehumidifierInternalControlI;
import fr.sorbonne_u.components.ports.AbstractInboundPort;
import fr.sorbonne_u.exceptions.PreconditionException;

public class DehumidifierInternalControlInboundPort
extends		AbstractInboundPort
implements	DehumidifierInternalControlCI
{
	private static final long serialVersionUID = 1L;

	public DehumidifierInternalControlInboundPort(ComponentI owner) throws Exception
	{
		super(DehumidifierInternalControlCI.class, owner);
		assert owner instanceof DehumidifierInternalControlI :
			new PreconditionException("owner instanceof DehumidifierInternalControlI");
	}

	public DehumidifierInternalControlInboundPort(String uri, ComponentI owner) throws Exception
	{
		super(uri, DehumidifierInternalControlCI.class, owner);
		assert owner instanceof DehumidifierInternalControlI :
			new PreconditionException("owner instanceof DehumidifierInternalControlI");
	}

	@Override
	public boolean on() throws Exception
	{
		return this.getOwner().handleRequest(
				o -> ((DehumidifierInternalControlI) o).on());
	}

	@Override
	public boolean dehumidifying() throws Exception
	{
		return this.getOwner().handleRequest(
				o -> ((DehumidifierInternalControlI) o).dehumidifying());
	}

	@Override
	public TimedMeasure<Double> getTargetHumidity() throws Exception
	{
		return this.getOwner().handleRequest(
				o -> ((DehumidifierInternalControlI) o).getTargetHumidity());
	}

	@Override
	public TimedMeasure<Double> getCurrentHumidity() throws Exception
	{
		return this.getOwner().handleRequest(
				o -> ((DehumidifierInternalControlI) o).getCurrentHumidity());
	}

	@Override
	public void startDehumidifying() throws Exception
	{
		this.getOwner().handleRequest(
				o -> {
					((DehumidifierInternalControlI) o).startDehumidifying();
					return null;
				});
	}

	@Override
	public void stopDehumidifying() throws Exception
	{
		this.getOwner().handleRequest(
				o -> {
					((DehumidifierInternalControlI) o).stopDehumidifying();
					return null;
				});
	}
}
