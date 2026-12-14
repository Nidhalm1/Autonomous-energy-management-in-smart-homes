package fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier;

public interface DehumidifierInternalControlI
extends		DehumidifierStateI
{
	public static boolean	staticInvariants()
	{
		return DehumidifierStateI.staticInvariants();
	}

	public boolean	dehumidifying() throws Exception;
	public void		startDehumidifying() throws Exception;
	public void		stopDehumidifying() throws Exception;
}
