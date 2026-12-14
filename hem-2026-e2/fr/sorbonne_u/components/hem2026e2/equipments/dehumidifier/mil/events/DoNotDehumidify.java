package fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.events;

import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.Dehumidifier.DehumidifierState;
import fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.DehumidifierOperationI;
import fr.sorbonne_u.devs_simulation.exceptions.NeoSim4JavaException;
import fr.sorbonne_u.devs_simulation.models.events.Event;
import fr.sorbonne_u.devs_simulation.models.events.EventI;
import fr.sorbonne_u.devs_simulation.models.interfaces.AtomicModelI;
import fr.sorbonne_u.devs_simulation.models.time.Time;

public class DoNotDehumidify
extends		Event
implements	DehumidifierEventI
{
	private static final long serialVersionUID = 1L;

	public DoNotDehumidify(Time timeOfOccurrence)
	{
		super(timeOfOccurrence, null);
	}

	@Override
	public boolean hasPriorityOver(EventI e)
	{
		return e instanceof SwitchOffDehumidifier;
	}

	@Override
	public void executeOn(AtomicModelI model)
	{
		assert model instanceof DehumidifierOperationI :
			new NeoSim4JavaException("model instanceof DehumidifierOperationI");
		DehumidifierOperationI d = (DehumidifierOperationI) model;
		assert d.getState() == DehumidifierState.DEHUMIDIFYING :
			new NeoSim4JavaException("model should be DEHUMIDIFYING, is " + d.getState());
		d.setState(DehumidifierState.ON);
	}
}
