package fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.connections;

import fr.sorbonne_u.alasca.physical_data.TimedMeasure;
import fr.sorbonne_u.components.connectors.AbstractConnector;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.DehumidifierInternalControlCI;

public class DehumidifierInternalControlConnector
extends		AbstractConnector
implements	DehumidifierInternalControlCI
{
	@Override
	public boolean on() throws Exception
	{
		return ((DehumidifierInternalControlCI) this.offering).on();
	}

	@Override
	public boolean dehumidifying() throws Exception
	{
		return ((DehumidifierInternalControlCI) this.offering).dehumidifying();
	}

	@Override
	public TimedMeasure<Double> getTargetHumidity() throws Exception
	{
		return ((DehumidifierInternalControlCI) this.offering).getTargetHumidity();
	}

	@Override
	public TimedMeasure<Double> getCurrentHumidity() throws Exception
	{
		return ((DehumidifierInternalControlCI) this.offering).getCurrentHumidity();
	}

	@Override
	public void startDehumidifying() throws Exception
	{
		((DehumidifierInternalControlCI) this.offering).startDehumidifying();
	}

	@Override
	public void stopDehumidifying() throws Exception
	{
		((DehumidifierInternalControlCI) this.offering).stopDehumidifying();
	}
}
