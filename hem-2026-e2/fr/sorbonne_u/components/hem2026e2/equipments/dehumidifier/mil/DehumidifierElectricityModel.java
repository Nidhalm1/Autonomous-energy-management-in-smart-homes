package fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil;

import java.util.ArrayList;
import java.util.concurrent.TimeUnit;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.Dehumidifier.DehumidifierState;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.DehumidifierExternalControlI;
import fr.sorbonne_u.components.hem2026e1.equipments.meter.ElectricMeterImplementationI;
import fr.sorbonne_u.components.hem2026e2.GlobalReportI;
import fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.events.DehumidifierEventI;
import fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.events.Dehumidify;
import fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.events.DoNotDehumidify;
import fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.events.SetPowerDehumidifier;
import fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.events.SwitchOffDehumidifier;
import fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.events.SwitchOnDehumidifier;
import fr.sorbonne_u.components.hem2026e2.utils.Electricity;
import fr.sorbonne_u.devs_simulation.exceptions.NeoSim4JavaException;
import fr.sorbonne_u.devs_simulation.hioa.annotations.ExportedVariable;
import fr.sorbonne_u.devs_simulation.hioa.annotations.ModelExportedVariable;
import fr.sorbonne_u.devs_simulation.hioa.models.AtomicHIOA;
import fr.sorbonne_u.devs_simulation.hioa.models.vars.Value;
import fr.sorbonne_u.devs_simulation.models.annotations.ModelExternalEvents;
import fr.sorbonne_u.devs_simulation.models.events.Event;
import fr.sorbonne_u.devs_simulation.models.events.EventI;
import fr.sorbonne_u.devs_simulation.models.time.Duration;
import fr.sorbonne_u.devs_simulation.models.time.Time;
import fr.sorbonne_u.devs_simulation.simulators.interfaces.AtomicSimulatorI;
import fr.sorbonne_u.devs_simulation.simulators.interfaces.SimulationReportI;
import fr.sorbonne_u.devs_simulation.utils.AssertionChecking;
import fr.sorbonne_u.devs_simulation.utils.Pair;
import fr.sorbonne_u.devs_simulation.utils.StandardLogger;

@ModelExternalEvents(imported = {
	SwitchOnDehumidifier.class,
	SwitchOffDehumidifier.class,
	SetPowerDehumidifier.class,
	Dehumidify.class,
	DoNotDehumidify.class
})
@ModelExportedVariable(name = "currentIntensity", type = Double.class)
@ModelExportedVariable(name = "currentDehumidifyingPower", type = Double.class)
public class DehumidifierElectricityModel
extends		AtomicHIOA
implements	DehumidifierOperationI
{
	private static final long	serialVersionUID = 1L;
	public static final String	URI = DehumidifierElectricityModel.class.getSimpleName();
	public static boolean		VERBOSE = false;
	public static boolean		DEBUG = false;

	protected DehumidifierState	currentState = DehumidifierState.OFF;
	protected boolean			consumptionHasChanged = false;
	protected double			totalConsumption;

	@ExportedVariable(type = Double.class)
	protected final Value<Double> currentDehumidifyingPower = new Value<Double>(this);
	@ExportedVariable(type = Double.class)
	protected final Value<Double> currentIntensity = new Value<Double>(this);

	protected static boolean implementationInvariants(DehumidifierElectricityModel instance)
	{
		assert instance != null : new NeoSim4JavaException("instance != null");
		boolean ret = true;
		ret &= AssertionChecking.checkImplementationInvariant(
				instance.currentState != null,
				DehumidifierElectricityModel.class, instance, "currentState != null");
		ret &= AssertionChecking.checkImplementationInvariant(
				instance.totalConsumption >= 0.0,
				DehumidifierElectricityModel.class, instance, "totalConsumption >= 0.0");
		ret &= AssertionChecking.checkImplementationInvariant(
				!instance.currentDehumidifyingPower.isInitialised() ||
					instance.currentDehumidifyingPower.getValue() >= 0.0,
				DehumidifierElectricityModel.class, instance,
				"currentDehumidifyingPower >= 0.0");
		ret &= AssertionChecking.checkImplementationInvariant(
				!instance.currentIntensity.isInitialised() ||
					instance.currentIntensity.getValue() >= 0.0,
				DehumidifierElectricityModel.class, instance,
				"currentIntensity >= 0.0");
		return ret;
	}

	public static boolean staticInvariants()
	{
		boolean ret = DehumidifierSimulationConfigurationI.staticInvariants();
		ret &= AssertionChecking.checkStaticInvariant(
				URI != null && !URI.isEmpty(),
				DehumidifierElectricityModel.class, "URI valid");
		return ret;
	}

	public DehumidifierElectricityModel(
		String uri,
		TimeUnit simulatedTimeUnit,
		AtomicSimulatorI simulationEngine
		) throws Exception
	{
		super(uri, simulatedTimeUnit, simulationEngine);
		this.getSimulationEngine().setLogger(new StandardLogger());
		assert implementationInvariants(this);
		assert staticInvariants();
	}

	@Override
	public void setState(DehumidifierState s)
	{
		DehumidifierState old = this.currentState;
		this.currentState = s;
		if (old != s) {
			this.consumptionHasChanged = true;
		}
		assert implementationInvariants(this);
	}

	@Override
	public DehumidifierState getState()
	{
		return this.currentState;
	}

	public void setCurrentDehumidifyingPower(double newPower, Time t)
	{
		assert newPower >= 0.0 &&
			   newPower <= DehumidifierExternalControlI.MAX_POWER_LEVEL.getData() :
			new NeoSim4JavaException("newPower out of bounds: " + newPower);

		double oldPower = this.currentDehumidifyingPower.getValue();
		this.currentDehumidifyingPower.setNewValue(newPower, t);
		if (newPower != oldPower) {
			this.consumptionHasChanged = true;
		}
		assert implementationInvariants(this);
	}

	@Override
	public void initialiseState(Time initialTime)
	{
		super.initialiseState(initialTime);
		this.currentState = DehumidifierState.OFF;
		this.consumptionHasChanged = false;
		this.totalConsumption = 0.0;

		if (VERBOSE) {
			this.logMessage("simulation begins.");
		}
		assert implementationInvariants(this);
	}

	@Override
	public boolean useFixpointInitialiseVariables()
	{
		return true;
	}

	@Override
	public Pair<Integer, Integer> fixpointInitialiseVariables()
	{
		if (!this.currentIntensity.isInitialised() ||
				!this.currentDehumidifyingPower.isInitialised()) {
			this.currentIntensity.initialise(0.0);
			this.currentDehumidifyingPower.initialise(
					DehumidifierExternalControlI.MAX_POWER_LEVEL.getData());
			if (VERBOSE) {
				this.logMessage("new consumption: " +
						this.currentIntensity.getValue() + " " +
						ElectricMeterImplementationI.POWER_UNIT + " at " +
						this.currentIntensity.getTime() + ".");
			}
			return new Pair<>(2, 0);
		}
		return new Pair<>(0, 0);
	}

	@Override
	public ArrayList<EventI> output()
	{
		return null;
	}

	@Override
	public Duration timeAdvance()
	{
		if (this.consumptionHasChanged) {
			this.consumptionHasChanged = false;
			return Duration.zero(this.getSimulatedTimeUnit());
		}
		return Duration.INFINITY;
	}

	@Override
	public void userDefinedInternalTransition(Duration elapsedTime)
	{
		super.userDefinedInternalTransition(elapsedTime);
		Time t = this.getCurrentStateTime();

		if (this.currentState == DehumidifierState.ON) {
			this.currentIntensity.setNewValue(
					DehumidifierExternalControlI.NOT_DEHUMIDIFYING_POWER.getData() /
						DehumidifierExternalControlI.TENSION.getData(), t);
		} else if (this.currentState == DehumidifierState.DEHUMIDIFYING) {
			this.currentIntensity.setNewValue(
					this.currentDehumidifyingPower.getValue() /
						DehumidifierExternalControlI.TENSION.getData(), t);
		} else {
			assert this.currentState == DehumidifierState.OFF;
			this.currentIntensity.setNewValue(0.0, t);
		}

		if (VERBOSE) {
			this.logMessage("new consumption: " +
					this.currentIntensity.getValue() + " " +
					ElectricMeterImplementationI.POWER_UNIT + " (state " +
					this.currentState + ") at " +
					this.currentIntensity.getTime() + ".");
		}
		assert implementationInvariants(this);
	}

	@Override
	public void userDefinedExternalTransition(Duration elapsedTime)
	{
		super.userDefinedExternalTransition(elapsedTime);
		ArrayList<EventI> currentEvents = this.getStoredEventAndReset();
		assert currentEvents != null && !currentEvents.isEmpty();

		this.totalConsumption += Electricity.computeConsumption(
				elapsedTime,
				DehumidifierExternalControlI.TENSION.getData() *
					this.currentIntensity.getValue());

		for (EventI e : currentEvents) {
			Event ce = (Event) e;
			assert ce instanceof DehumidifierEventI;
			if (VERBOSE) {
				this.logMessage("execute external event: " + ce.eventAsString() + ".");
			}
			ce.executeOn(this);
		}
		assert implementationInvariants(this);
	}

	@Override
	public void endSimulation(Time endTime)
	{
		Duration d = endTime.subtract(this.getCurrentStateTime());
		this.totalConsumption += Electricity.computeConsumption(
				d,
				DehumidifierExternalControlI.TENSION.getData() *
					this.currentIntensity.getValue());
		if (VERBOSE) {
			this.logMessage("simulation ends; total energy consumed = " +
					this.totalConsumption + " kwh.");
		}
		super.endSimulation(endTime);
	}

	public static class DehumidifierElectricityReport
	implements SimulationReportI, GlobalReportI
	{
		private static final long serialVersionUID = 1L;
		protected final String modelURI;
		protected final double totalConsumption;

		public DehumidifierElectricityReport(String modelURI, double totalConsumption)
		{
			this.modelURI = modelURI;
			this.totalConsumption = totalConsumption;
		}

		@Override
		public String getModelURI() { return this.modelURI; }

		@Override
		public String printout(String indent)
		{
			return indent + "---\n" +
				   indent + "|" + this.modelURI + " report\n" +
				   indent + "|total consumption in kwh = " + this.totalConsumption + ".\n" +
				   indent + "---\n";
		}

		@Override
		public String toString() { return this.printout(""); }
	}

	@Override
	public SimulationReportI getFinalReport()
	{
		return new DehumidifierElectricityReport(this.getURI(), this.totalConsumption);
	}
}
