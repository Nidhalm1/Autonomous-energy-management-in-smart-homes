package fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.events;

import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.Dehumidifier.DehumidifierState;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.DehumidifierExternalControlI;
import fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.DehumidifierElectricityModel;
import fr.sorbonne_u.devs_simulation.exceptions.NeoSim4JavaException;
import fr.sorbonne_u.devs_simulation.models.events.Event;
import fr.sorbonne_u.devs_simulation.models.events.EventI;
import fr.sorbonne_u.devs_simulation.models.events.EventInformationI;
import fr.sorbonne_u.devs_simulation.models.interfaces.AtomicModelI;
import fr.sorbonne_u.devs_simulation.models.time.Time;

public class SetPowerDehumidifier
extends		Event
implements	DehumidifierEventI
{
	public static class PowerValue
	implements EventInformationI
	{
		private static final long serialVersionUID = 1L;
		protected final double power;

		public PowerValue(double power)
		{
			super();
			assert power >= 0.0 &&
				   power <= DehumidifierExternalControlI.MAX_POWER_LEVEL.getData() :
				new NeoSim4JavaException("power in [0.0, MAX_POWER_LEVEL]");
			this.power = power;
		}

		public double getPower() { return this.power; }

		@Override
		public String toString()
		{
			return "PowerValue[" + this.power + "]";
		}
	}

	private static final long serialVersionUID = 1L;
	protected final PowerValue powerValue;

	public SetPowerDehumidifier(Time timeOfOccurrence, EventInformationI content)
	{
		super(timeOfOccurrence, content);
		assert content instanceof PowerValue :
			new NeoSim4JavaException("content must be a PowerValue");
		this.powerValue = (PowerValue) content;
	}

	@Override
	public boolean hasPriorityOver(EventI e)
	{
		return !(e instanceof SwitchOnDehumidifier);
	}

	@Override
	public void executeOn(AtomicModelI model)
	{
		assert model instanceof DehumidifierElectricityModel :
			new NeoSim4JavaException("model instanceof DehumidifierElectricityModel");
		DehumidifierElectricityModel d = (DehumidifierElectricityModel) model;
		assert d.getState() != DehumidifierState.OFF :
			new NeoSim4JavaException("model should not be OFF");
		d.setCurrentDehumidifyingPower(this.powerValue.getPower(),
									   this.getTimeOfOccurrence());
	}
}
