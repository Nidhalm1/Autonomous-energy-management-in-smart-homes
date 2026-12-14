package fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.connections;

import fr.sorbonne_u.alasca.physical_data.Measure;
import fr.sorbonne_u.components.ComponentI;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.Dehumidifier;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.DehumidifierExternalControlJava4CI;

public class DehumidifierExternalControlJava4InboundPort
extends		DehumidifierExternalControlInboundPort
implements	DehumidifierExternalControlJava4CI
{
	private static final long serialVersionUID = 1L;

	public DehumidifierExternalControlJava4InboundPort(ComponentI owner) throws Exception
	{
		super(DehumidifierExternalControlJava4CI.class, owner);
	}

	public DehumidifierExternalControlJava4InboundPort(String uri, ComponentI owner) throws Exception
	{
		super(uri, DehumidifierExternalControlJava4CI.class, owner);
	}

	@Override
	public double getMaxPowerLevelJava4() throws Exception
	{
		return this.getMaxPowerLevel().getData();
	}

	@Override
	public void setCurrentPowerLevelJava4(double powerLevel) throws Exception
	{
		this.setCurrentPowerLevel(
				new Measure<Double>(powerLevel, Dehumidifier.POWER_UNIT));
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
