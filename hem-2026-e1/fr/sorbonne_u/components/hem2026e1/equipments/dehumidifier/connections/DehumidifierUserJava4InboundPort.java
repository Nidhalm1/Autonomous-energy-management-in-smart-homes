package fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.connections;

import fr.sorbonne_u.alasca.physical_data.Measure;
import fr.sorbonne_u.components.ComponentI;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.Dehumidifier;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.DehumidifierUserCI;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.DehumidifierUserI;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.DehumidifierUserJava4CI;
import fr.sorbonne_u.exceptions.PreconditionException;

public class DehumidifierUserJava4InboundPort
extends		DehumidifierUserInboundPort
implements	DehumidifierUserJava4CI
{
	private static final long serialVersionUID = 1L;

	public DehumidifierUserJava4InboundPort(ComponentI owner) throws Exception
	{
		super(DehumidifierUserCI.class, owner);
		assert owner instanceof DehumidifierUserI :
			new PreconditionException("owner instanceof DehumidifierUserI");
	}

	public DehumidifierUserJava4InboundPort(String uri, ComponentI owner) throws Exception
	{
		super(uri, DehumidifierUserCI.class, owner);
		assert owner instanceof DehumidifierUserI :
			new PreconditionException("owner instanceof DehumidifierUserI");
	}

	@Override
	public void setTargetHumidityJava4(double target) throws Exception
	{
		this.setTargetHumidity(new Measure<Double>(target, Dehumidifier.HUMIDITY_UNIT));
	}

	@Override
	public double getMaxPowerLevelJava4() throws Exception
	{
		return this.getMaxPowerLevel().getData();
	}

	@Override
	public void setCurrentPowerLevelJava4(double powerLevel) throws Exception
	{
		this.setCurrentPowerLevel(new Measure<Double>(powerLevel, Dehumidifier.POWER_UNIT));
	}

	@Override
	public double getCurrentPowerLevelJava4() throws Exception
	{
		return this.getCurrentPowerLevel().getMeasure().getData();
	}

	@Override
	public double getTargetHumidityJava4() throws Exception
	{
		return this.getTargetHumidity().getMeasure().getData();
	}

	@Override
	public double getCurrentHumidityJava4() throws Exception
	{
		return this.getCurrentHumidity().getMeasure().getData();
	}
}
