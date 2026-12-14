package fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil;

import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.Dehumidifier.DehumidifierState;

public interface DehumidifierOperationI
{
	public void					setState(DehumidifierState s);
	public DehumidifierState	getState();
}
