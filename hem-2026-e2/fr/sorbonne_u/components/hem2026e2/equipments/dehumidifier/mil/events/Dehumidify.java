package fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.events;

import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.Dehumidifier.DehumidifierState;
import fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.DehumidifierOperationI;
import fr.sorbonne_u.devs_simulation.exceptions.NeoSim4JavaException;
import fr.sorbonne_u.devs_simulation.models.events.Event;
import fr.sorbonne_u.devs_simulation.models.events.EventI;
import fr.sorbonne_u.devs_simulation.models.interfaces.AtomicModelI;
import fr.sorbonne_u.devs_simulation.models.time.Time;

public class Dehumidify
extends		Event
implements	DehumidifierEventI
{
	private static final long serialVersionUID = 1L;

	public Dehumidify(Time timeOfOccurrence)
	{
		super(timeOfOccurrence, null);
	}

	@Override
	public boolean hasPriorityOver(EventI e)
	{
		if (e instanceof SwitchOnDehumidifier || e instanceof SetPowerDehumidifier) {
			return false;
		}
		return true;
	}

	@Override
	public void executeOn(AtomicModelI model)
	{
		assert model instanceof DehumidifierOperationI :
			new NeoSim4JavaException("model instanceof DehumidifierOperationI");
		DehumidifierOperationI d = (DehumidifierOperationI) model;
		assert d.getState() == DehumidifierState.ON :
			new NeoSim4JavaException("model should be ON, is " + d.getState());
		d.setState(DehumidifierState.DEHUMIDIFYING);
	}
}
