package fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.connections;

import fr.sorbonne_u.alasca.physical_data.Measure;
import fr.sorbonne_u.alasca.physical_data.TimedMeasure;
import fr.sorbonne_u.components.ComponentI;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.DehumidifierUserCI;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.DehumidifierUserI;
import fr.sorbonne_u.components.interfaces.OfferedCI;
import fr.sorbonne_u.components.ports.AbstractInboundPort;
import fr.sorbonne_u.exceptions.PreconditionException;

public class DehumidifierUserInboundPort
extends		AbstractInboundPort
implements	DehumidifierUserCI
{
	private static final long serialVersionUID = 1L;

	public DehumidifierUserInboundPort(ComponentI owner) throws Exception
	{
		super(DehumidifierUserCI.class, owner);
		assert owner instanceof DehumidifierUserI :
			new PreconditionException("owner instanceof DehumidifierUserI");
	}

	public DehumidifierUserInboundPort(String uri, ComponentI owner) throws Exception
	{
		super(uri, DehumidifierUserCI.class, owner);
		assert owner instanceof DehumidifierUserI :
			new PreconditionException("owner instanceof DehumidifierUserI");
	}

	protected DehumidifierUserInboundPort(
		Class<? extends OfferedCI> implementedInterface,
		ComponentI owner
		) throws Exception
	{
		super(implementedInterface, owner);
		assert owner instanceof DehumidifierUserI :
			new PreconditionException("owner instanceof DehumidifierUserI");
	}

	protected DehumidifierUserInboundPort(
		String uri,
		Class<? extends OfferedCI> implementedInterface,
		ComponentI owner
		) throws Exception
	{
		super(uri, implementedInterface, owner);
		assert owner instanceof DehumidifierUserI :
			new PreconditionException("owner instanceof DehumidifierUserI");
	}

	@Override
	public boolean on() throws Exception
	{
		return this.getOwner().handleRequest(o -> ((DehumidifierUserI) o).on());
	}

	@Override
	public void switchOn() throws Exception
	{
		this.getOwner().handleRequest(o -> { ((DehumidifierUserI) o).switchOn(); return null; });
	}

	@Override
	public void switchOff() throws Exception
	{
		this.getOwner().handleRequest(o -> { ((DehumidifierUserI) o).switchOff(); return null; });
	}

	@Override
	public void setTargetHumidity(Measure<Double> target) throws Exception
	{
		this.getOwner().handleRequest(
				o -> { ((DehumidifierUserI) o).setTargetHumidity(target); return null; });
	}

	@Override
	public TimedMeasure<Double> getTargetHumidity() throws Exception
	{
		return this.getOwner().handleRequest(
				o -> ((DehumidifierUserI) o).getTargetHumidity());
	}

	@Override
	public TimedMeasure<Double> getCurrentHumidity() throws Exception
	{
		return this.getOwner().handleRequest(
				o -> ((DehumidifierUserI) o).getCurrentHumidity());
	}

	@Override
	public Measure<Double> getMaxPowerLevel() throws Exception
	{
		return this.getOwner().handleRequest(
				o -> ((DehumidifierUserI) o).getMaxPowerLevel());
	}

	@Override
	public TimedMeasure<Double> getCurrentPowerLevel() throws Exception
	{
		return this.getOwner().handleRequest(
				o -> ((DehumidifierUserI) o).getCurrentPowerLevel());
	}

	@Override
	public void setCurrentPowerLevel(Measure<Double> powerLevel) throws Exception
	{
		this.getOwner().handleRequest(
				o -> { ((DehumidifierUserI) o).setCurrentPowerLevel(powerLevel); return null; });
	}
}
