package fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.connections;

import fr.sorbonne_u.alasca.physical_data.Measure;
import fr.sorbonne_u.alasca.physical_data.TimedMeasure;
import fr.sorbonne_u.components.ComponentI;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.DehumidifierExternalControlCI;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.DehumidifierExternalControlI;
import fr.sorbonne_u.components.interfaces.OfferedCI;
import fr.sorbonne_u.components.ports.AbstractInboundPort;
import fr.sorbonne_u.exceptions.PreconditionException;

public class DehumidifierExternalControlInboundPort
extends		AbstractInboundPort
implements	DehumidifierExternalControlCI
{
	private static final long serialVersionUID = 1L;

	public DehumidifierExternalControlInboundPort(ComponentI owner) throws Exception
	{
		super(DehumidifierExternalControlCI.class, owner);
		assert owner instanceof DehumidifierExternalControlI :
			new PreconditionException("owner instanceof DehumidifierExternalControlI");
	}

	public DehumidifierExternalControlInboundPort(String uri, ComponentI owner) throws Exception
	{
		super(uri, DehumidifierExternalControlCI.class, owner);
		assert owner instanceof DehumidifierExternalControlI :
			new PreconditionException("owner instanceof DehumidifierExternalControlI");
	}

	protected DehumidifierExternalControlInboundPort(
		Class<? extends OfferedCI> implementedInterface,
		ComponentI owner
		) throws Exception
	{
		super(implementedInterface, owner);
		assert owner instanceof DehumidifierExternalControlI :
			new PreconditionException("owner instanceof DehumidifierExternalControlI");
	}

	protected DehumidifierExternalControlInboundPort(
		String uri,
		Class<? extends OfferedCI> implementedInterface,
		ComponentI owner
		) throws Exception
	{
		super(uri, implementedInterface, owner);
		assert owner instanceof DehumidifierExternalControlI :
			new PreconditionException("owner instanceof DehumidifierExternalControlI");
	}

	@Override
	public boolean on() throws Exception
	{
		return this.getOwner().handleRequest(
				o -> ((DehumidifierExternalControlI) o).on());
	}

	@Override
	public TimedMeasure<Double> getTargetHumidity() throws Exception
	{
		return this.getOwner().handleRequest(
				o -> ((DehumidifierExternalControlI) o).getTargetHumidity());
	}

	@Override
	public TimedMeasure<Double> getCurrentHumidity() throws Exception
	{
		return this.getOwner().handleRequest(
				o -> ((DehumidifierExternalControlI) o).getCurrentHumidity());
	}

	@Override
	public Measure<Double> getMaxPowerLevel() throws Exception
	{
		return this.getOwner().handleRequest(
				o -> ((DehumidifierExternalControlI) o).getMaxPowerLevel());
	}

	@Override
	public TimedMeasure<Double> getCurrentPowerLevel() throws Exception
	{
		return this.getOwner().handleRequest(
				o -> ((DehumidifierExternalControlI) o).getCurrentPowerLevel());
	}

	@Override
	public void setCurrentPowerLevel(Measure<Double> powerLevel) throws Exception
	{
		this.getOwner().handleRequest(
				o -> {
					((DehumidifierExternalControlI) o).setCurrentPowerLevel(powerLevel);
					return null;
				});
	}
}
