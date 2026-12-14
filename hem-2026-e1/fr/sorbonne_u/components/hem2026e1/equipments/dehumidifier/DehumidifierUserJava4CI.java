package fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier;

public interface DehumidifierUserJava4CI
extends		DehumidifierUserCI
{
	public void		setTargetHumidityJava4(double target) throws Exception;
	public double	getMaxPowerLevelJava4() throws Exception;
	public void		setCurrentPowerLevelJava4(double powerLevel) throws Exception;
	public double	getCurrentPowerLevelJava4() throws Exception;
	public double	getTargetHumidityJava4() throws Exception;
	public double	getCurrentHumidityJava4() throws Exception;
}
