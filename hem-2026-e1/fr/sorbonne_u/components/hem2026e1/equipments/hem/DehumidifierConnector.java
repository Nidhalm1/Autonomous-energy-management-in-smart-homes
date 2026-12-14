package fr.sorbonne_u.components.hem2026e1.equipments.hem;

import fr.sorbonne_u.components.connectors.AbstractConnector;
import fr.sorbonne_u.components.hem2026.bases.AdjustableCI;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.DehumidifierExternalControlJava4CI;
import fr.sorbonne_u.exceptions.PostconditionException;
import fr.sorbonne_u.exceptions.PreconditionException;

/**
 * Manual connector adapting {@code DehumidifierExternalControlJava4CI}
 * to the HEM generic interface {@code AdjustableCI}.
 *
 * Modes 1..5 map linearly from 0.0 W (mode 1) to MAX_POWER_LEVEL = 660.0 W (mode 5):
 *   mode 1 ->   0 W
 *   mode 2 -> 165 W
 *   mode 3 -> 330 W
 *   mode 4 -> 495 W
 *   mode 5 -> 660 W
 */
public class DehumidifierConnector
extends		AbstractConnector
implements	AdjustableCI
{
	public static final int		MAX_MODE = 5;
	/** above 80% RH, emergency reaches 1.0 (mold/condensation risk). */
	public static final double	MAX_ADMISSIBLE_HUMIDITY = 80.0;
	/** if currentHumidity exceeds targetHumidity by >= 20% RH, emergency = 1.0. */
	public static final double	MAX_ADMISSIBLE_DELTA = 20.0;

	protected int		currentMode;
	protected boolean	isSuspended;

	public DehumidifierConnector()
	{
		super();
		this.currentMode = MAX_MODE;
		this.isSuspended = false;
	}

	protected double computePowerLevel(int mode) throws Exception
	{
		assert mode > 0 && mode <= MAX_MODE :
			new PreconditionException("mode > 0 && mode <= MAX_MODE");

		double maxPower = ((DehumidifierExternalControlJava4CI) this.offering)
								.getMaxPowerLevelJava4();
		return (mode - 1) * maxPower / (MAX_MODE - 1);
	}

	protected void setNewPowerLevel(double newPowerLevel) throws Exception
	{
		assert newPowerLevel >= 0.0 :
			new PreconditionException("newPowerLevel >= 0.0");

		DehumidifierExternalControlJava4CI d =
				(DehumidifierExternalControlJava4CI) this.offering;
		double maxPower = d.getMaxPowerLevelJava4();
		if (newPowerLevel > maxPower) {
			newPowerLevel = maxPower;
		}
		d.setCurrentPowerLevelJava4(newPowerLevel);
	}

	protected void computeAndSetNewPowerLevel(int newMode) throws Exception
	{
		double newPower = this.computePowerLevel(newMode);
		this.setNewPowerLevel(newPower);
	}

	@Override
	public int maxMode() throws Exception
	{
		return MAX_MODE;
	}

	@Override
	public boolean upMode() throws Exception
	{
		assert !this.suspended() : new PreconditionException("!suspended()");
		assert this.currentMode() < MAX_MODE :
			new PreconditionException("currentMode() < MAX_MODE");

		try {
			this.computeAndSetNewPowerLevel(this.currentMode + 1);
			this.currentMode++;
		} catch (Exception e) {
			return false;
		}
		return true;
	}

	@Override
	public boolean downMode() throws Exception
	{
		assert !this.suspended() : new PreconditionException("!suspended()");
		assert this.currentMode() > 1 :
			new PreconditionException("currentMode() > 1");

		try {
			this.computeAndSetNewPowerLevel(this.currentMode - 1);
			this.currentMode--;
		} catch (Exception e) {
			return false;
		}
		return true;
	}

	@Override
	public boolean setMode(int modeIndex) throws Exception
	{
		assert !this.suspended() : new PreconditionException("!suspended()");
		assert modeIndex > 0 && modeIndex <= this.maxMode() :
			new PreconditionException("modeIndex > 0 && modeIndex <= maxMode()");

		try {
			this.computeAndSetNewPowerLevel(modeIndex);
			this.currentMode = modeIndex;
		} catch (Exception e) {
			return false;
		}
		return true;
	}

	@Override
	public int currentMode() throws Exception
	{
		assert !this.suspended() : new PreconditionException("!suspended()");
		return this.currentMode;
	}

	@Override
	public double getModeConsumption(int modeIndex) throws Exception
	{
		assert modeIndex > 0 && modeIndex <= this.maxMode() :
			new PreconditionException("modeIndex > 0 && modeIndex <= maxMode()");
		return this.computePowerLevel(modeIndex);
	}

	@Override
	public boolean suspended() throws Exception
	{
		return this.isSuspended;
	}

	@Override
	public boolean suspend() throws Exception
	{
		assert !this.suspended() : new PreconditionException("!suspended()");

		try {
			((DehumidifierExternalControlJava4CI) this.offering)
					.setCurrentPowerLevelJava4(0.0);
			this.isSuspended = true;
		} catch (Exception e) {
			return false;
		}
		return true;
	}

	@Override
	public boolean resume() throws Exception
	{
		assert this.suspended() : new PreconditionException("suspended()");

		try {
			this.computeAndSetNewPowerLevel(this.currentMode);
			this.isSuspended = false;
		} catch (Exception e) {
			return false;
		}
		return true;
	}

	@Override
	public double emergency() throws Exception
	{
		assert this.suspended() : new PreconditionException("suspended()");

		DehumidifierExternalControlJava4CI d =
				(DehumidifierExternalControlJava4CI) this.offering;
		double currentHumidity = d.getCurrentHumidityJava4();
		double targetHumidity = d.getTargetHumidityJava4();
		double delta = currentHumidity - targetHumidity;

		double ret;
		if (delta <= 0.0) {
			ret = 0.0;
		} else if (currentHumidity >= MAX_ADMISSIBLE_HUMIDITY ||
				   delta >= MAX_ADMISSIBLE_DELTA) {
			ret = 1.0;
		} else {
			ret = delta / MAX_ADMISSIBLE_DELTA;
		}

		assert ret >= 0.0 && ret <= 1.0 :
			new PostconditionException("return >= 0.0 && return <= 1.0");
		return ret;
	}
}
