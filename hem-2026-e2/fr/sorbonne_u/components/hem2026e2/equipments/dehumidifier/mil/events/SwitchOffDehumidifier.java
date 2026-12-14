package fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.events;

import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.Dehumidifier.DehumidifierState;
import fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.DehumidifierElectricityModel;
import fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.DehumidifierHumidityModel;
import fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.DehumidifierOperationI;
import fr.sorbonne_u.devs_simulation.exceptions.NeoSim4JavaException;
import fr.sorbonne_u.devs_simulation.models.events.Event;
import fr.sorbonne_u.devs_simulation.models.events.EventI;
import fr.sorbonne_u.devs_simulation.models.interfaces.AtomicModelI;
import fr.sorbonne_u.devs_simulation.models.time.Time;

public class SwitchOffDehumidifier
extends		Event
implements	DehumidifierEventI
{
	private static final long serialVersionUID = 1L;

	public SwitchOffDehumidifier(Time timeOfOccurrence)
	{
		super(timeOfOccurrence, null);
	}

	@Override
	public boolean hasPriorityOver(EventI e)
	{
		return false;
	}

	@Override
	public void executeOn(AtomicModelI model)
	{
		assert model instanceof DehumidifierOperationI :
			new NeoSim4JavaException("model instanceof DehumidifierOperationI");
		if (model instanceof DehumidifierElectricityModel) {
			DehumidifierElectricityModel d = (DehumidifierElectricityModel) model;
			assert d.getState() != DehumidifierState.OFF :
				new NeoSim4JavaException("model should not be OFF");
			d.setState(DehumidifierState.OFF);
		} else if (model instanceof DehumidifierHumidityModel) {
			DehumidifierHumidityModel h = (DehumidifierHumidityModel) model;
			h.setState(DehumidifierState.ON);
		}
	}
}
