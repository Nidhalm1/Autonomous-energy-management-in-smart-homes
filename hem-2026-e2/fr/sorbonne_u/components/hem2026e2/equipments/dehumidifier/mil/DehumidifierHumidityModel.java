package fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil;

import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.Dehumidifier.DehumidifierState;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.DehumidifierExternalControlI;
import fr.sorbonne_u.components.hem2026e2.GlobalReportI;
import fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.events.DehumidifierEventI;
import fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.events.Dehumidify;
import fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.events.DoNotDehumidify;
import fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.events.SwitchOffDehumidifier;
import fr.sorbonne_u.devs_simulation.exceptions.NeoSim4JavaException;
import fr.sorbonne_u.devs_simulation.hioa.annotations.ExportedVariable;
import fr.sorbonne_u.devs_simulation.hioa.annotations.ImportedVariable;
import fr.sorbonne_u.devs_simulation.hioa.annotations.ModelExportedVariable;
import fr.sorbonne_u.devs_simulation.hioa.annotations.ModelImportedVariable;
import fr.sorbonne_u.devs_simulation.hioa.models.AtomicHIOA;
import fr.sorbonne_u.devs_simulation.hioa.models.vars.DerivableValue;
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

/**
 * Continuous HIOA model of room relative humidity (%RH) equipped with a
 * dehumidifier. Integrates the differential equation using Euler's method:
 *
 *   dH/dt = (H_ext - H) / VENTILATION_CONSTANT
 *           - [if DEHUMIDIFYING] MAX_EXTRACTION_RATE * (P / P_max) * ((H - MIN_AIR_HUMIDITY) / (100 - MIN_AIR_HUMIDITY))
 */
@ModelExternalEvents(imported = {
	SwitchOffDehumidifier.class,
	Dehumidify.class,
	DoNotDehumidify.class
})
@ModelImportedVariable(name = "externalHumidity", type = Double.class)
@ModelImportedVariable(name = "currentDehumidifyingPower", type = Double.class)
@ModelExportedVariable(name = "currentHumidity", type = Double.class)
public class DehumidifierHumidityModel
extends		AtomicHIOA
implements	DehumidifierOperationI
{
	private static final long	serialVersionUID = 1L;
	public static final String	URI = DehumidifierHumidityModel.class.getSimpleName();
	public static boolean		VERBOSE = false;
	public static boolean		DEBUG = false;

	/** initial room relative humidity (%RH). */
	public static double		INITIAL_HUMIDITY = 65.0;
	/** natural ventilation exchange constant (hours). */
	protected static double		VENTILATION_CONSTANT = 10.0;
	/** maximum extraction rate at full power when air is saturated (%RH/hour). */
	protected static double		MAX_EXTRACTION_RATE = 18.0;
	/** physical dry-air floor below which extraction vanishes (%RH). */
	protected static double		MIN_AIR_HUMIDITY = 15.0;
	protected static double		HUMIDITY_UPDATE_TOLERANCE = 0.0001;
	protected static double		POWER_TOLERANCE = 0.0001;
	/** Euler integration step: 60 seconds in hours. */
	protected static double		STEP = 60.0 / 3600.0;

	/** ON = not dehumidifying, DEHUMIDIFYING = actively extracting moisture. */
	protected DehumidifierState	currentState = DehumidifierState.ON;
	protected final Duration	integrationStep;
	protected double			humidityAcc;
	protected Time				start;
	protected double			meanHumidity;
	protected double			finalHumidity;

	@ImportedVariable(type = Double.class)
	protected Value<Double>					externalHumidity;
	@ImportedVariable(type = Double.class)
	protected Value<Double>					currentDehumidifyingPower;
	@ExportedVariable(type = Double.class)
	protected final DerivableValue<Double>	currentHumidity =
												new DerivableValue<Double>(this);

	protected static boolean implementationInvariants(DehumidifierHumidityModel instance)
	{
		assert instance != null : new NeoSim4JavaException("instance != null");
		boolean ret = true;
		ret &= AssertionChecking.checkImplementationInvariant(
				instance.currentState != null,
				DehumidifierHumidityModel.class, instance, "currentState != null");
		ret &= AssertionChecking.checkImplementationInvariant(
				instance.integrationStep.getSimulatedDuration() > 0.0,
				DehumidifierHumidityModel.class, instance, "integrationStep > 0");
		ret &= AssertionChecking.checkImplementationInvariant(
				instance.currentHumidity != null,
				DehumidifierHumidityModel.class, instance, "currentHumidity != null");
		return ret;
	}

	public static boolean staticInvariants()
	{
		boolean ret = DehumidifierSimulationConfigurationI.staticInvariants();
		ret &= AssertionChecking.checkStaticInvariant(
				URI != null && !URI.isEmpty(),
				DehumidifierHumidityModel.class, "URI valid");
		return ret;
	}

	public DehumidifierHumidityModel(
		String uri,
		TimeUnit simulatedTimeUnit,
		AtomicSimulatorI simulationEngine
		) throws Exception
	{
		super(uri, simulatedTimeUnit, simulationEngine);
		this.integrationStep = new Duration(STEP, simulatedTimeUnit);
		this.getSimulationEngine().setLogger(new StandardLogger());
		assert implementationInvariants(this);
		assert staticInvariants();
	}

	@Override
	public void setState(DehumidifierState s)
	{
		this.currentState = s;
		assert implementationInvariants(this);
	}

	@Override
	public DehumidifierState getState()
	{
		return this.currentState;
	}

	protected double computeDerivatives(Double current)
	{
		double derivative = 0.0;
		// Natural moisture exchange with outside air
		Time t = this.getCurrentStateTime();
		double extH = this.externalHumidity.evaluateAt(t);
		derivative += (extH - current) / VENTILATION_CONSTANT;

		// Active dehumidification contribution (reduces humidity)
		if (this.currentState == DehumidifierState.DEHUMIDIFYING) {
			double power = this.currentDehumidifyingPower.getValue();
			if (power > POWER_TOLERANCE && current > MIN_AIR_HUMIDITY) {
				double powerRatio = power /
						DehumidifierExternalControlI.MAX_POWER_LEVEL.getData();
				double moistureFactor =
						(current - MIN_AIR_HUMIDITY) / (100.0 - MIN_AIR_HUMIDITY);
				derivative -= MAX_EXTRACTION_RATE * powerRatio * moistureFactor;
			}
		}
		return derivative;
	}

	protected double computeNewHumidity(double deltaT)
	{
		Time t = this.currentHumidity.getTime();
		double oldH = this.currentHumidity.evaluateAt(t);
		double newH;
		if (deltaT > HUMIDITY_UPDATE_TOLERANCE) {
			double derivative = this.currentHumidity.getFirstDerivative();
			newH = oldH + derivative * deltaT;
		} else {
			newH = oldH;
		}
		// Keep relative humidity within physical bounds [0%, 100%]
		if (newH < 0.0) {
			newH = 0.0;
		} else if (newH > 100.0) {
			newH = 100.0;
		}
		this.humidityAcc += ((oldH + newH) / 2.0) * deltaT;
		return newH;
	}

	@Override
	public void initialiseState(Time initialTime)
	{
		this.currentState = DehumidifierState.ON;
		this.humidityAcc = 0.0;
		this.start = initialTime;
		if (VERBOSE) {
			this.logMessage("simulation begins.");
		}
		super.initialiseState(initialTime);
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
		int justInitialised = 0;
		int notInitialisedYet = 0;

		if (!this.currentHumidity.isInitialised() &&
				this.externalHumidity.isInitialised() &&
				this.currentDehumidifyingPower.isInitialised()) {
			double derivative = this.computeDerivatives(INITIAL_HUMIDITY);
			this.currentHumidity.initialise(INITIAL_HUMIDITY, derivative);
			justInitialised++;
			if (VERBOSE) {
				this.logMessage(String.format(Locale.US,
						"initialising current humidity at %.2f %%RH",
						this.currentHumidity.getValue()));
			}
		} else if (!this.currentHumidity.isInitialised()) {
			notInitialisedYet++;
		}
		return new Pair<>(justInitialised, notInitialisedYet);
	}

	@Override
	public ArrayList<EventI> output()
	{
		return null;
	}

	@Override
	public Duration timeAdvance()
	{
		return this.integrationStep;
	}

	@Override
	public void userDefinedInternalTransition(Duration elapsedTime)
	{
		double newH = this.computeNewHumidity(elapsedTime.getSimulatedDuration());
		double newDerivative = this.computeDerivatives(newH);
		this.currentHumidity.setNewValue(
				newH,
				newDerivative,
				new Time(this.getCurrentStateTime().getSimulatedTime(),
						 this.getSimulatedTimeUnit()));

		if (VERBOSE) {
			String mark = this.currentState == DehumidifierState.DEHUMIDIFYING
					? " (dehumidifying)" : " (-------------)";
			this.logMessage(String.format(Locale.US,
					"internal transition %.4f%s : %.2f %%RH",
					this.currentHumidity.getTime().getSimulatedTime(),
					mark,
					this.currentHumidity.getValue()));
		}

		super.userDefinedInternalTransition(elapsedTime);
		assert implementationInvariants(this);
	}

	@Override
	public void userDefinedExternalTransition(Duration elapsedTime)
	{
		ArrayList<EventI> currentEvents = this.getStoredEventAndReset();
		assert currentEvents != null && !currentEvents.isEmpty();

		double newH = this.computeNewHumidity(elapsedTime.getSimulatedDuration());
		for (EventI e : currentEvents) {
			Event ce = (Event) e;
			assert ce instanceof DehumidifierEventI;
			if (VERBOSE) {
				this.logMessage("executing external event: " + ce.eventAsString() + ".");
			}
			ce.executeOn(this);
		}
		double newDerivative = this.computeDerivatives(newH);
		this.currentHumidity.setNewValue(
				newH,
				newDerivative,
				new Time(this.getCurrentStateTime().getSimulatedTime() +
							elapsedTime.getSimulatedDuration(),
						 this.getSimulatedTimeUnit()));

		super.userDefinedExternalTransition(elapsedTime);
		assert implementationInvariants(this);
	}

	@Override
	public void endSimulation(Time endTime)
	{
		double duration = endTime.subtract(this.start).getSimulatedDuration();
		this.meanHumidity = duration > 0.0 ? this.humidityAcc / duration : INITIAL_HUMIDITY;
		this.finalHumidity = this.currentHumidity.getValue();
		if (VERBOSE) {
			this.logMessage(String.format(Locale.US,
					"simulation ends; mean = %.2f %%RH, final = %.2f %%RH.",
					this.meanHumidity, this.finalHumidity));
		}
		super.endSimulation(endTime);
	}

	public static class DehumidifierHumidityReport
	implements SimulationReportI, GlobalReportI
	{
		private static final long serialVersionUID = 1L;
		protected final String modelURI;
		protected final double meanHumidity;
		protected final double finalHumidity;

		public DehumidifierHumidityReport(
			String modelURI, double meanHumidity, double finalHumidity)
		{
			this.modelURI = modelURI;
			this.meanHumidity = meanHumidity;
			this.finalHumidity = finalHumidity;
		}

		@Override
		public String getModelURI() { return this.modelURI; }

		@Override
		public String printout(String indent)
		{
			return indent + "---\n" +
				   indent + "|" + this.modelURI + " report\n" +
				   indent + String.format(Locale.US,
						   "|mean humidity = %.2f %%RH, final humidity = %.2f %%RH.\n",
						   this.meanHumidity, this.finalHumidity) +
				   indent + "---\n";
		}

		@Override
		public String toString() { return this.printout(""); }
	}

	@Override
	public SimulationReportI getFinalReport()
	{
		return new DehumidifierHumidityReport(
				this.getURI(), this.meanHumidity, this.finalHumidity);
	}
}
