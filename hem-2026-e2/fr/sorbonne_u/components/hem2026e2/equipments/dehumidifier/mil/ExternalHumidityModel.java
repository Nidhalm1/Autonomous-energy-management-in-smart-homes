package fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil;

import java.util.ArrayList;
import java.util.concurrent.TimeUnit;
import fr.sorbonne_u.devs_simulation.hioa.annotations.ExportedVariable;
import fr.sorbonne_u.devs_simulation.hioa.annotations.ModelExportedVariable;
import fr.sorbonne_u.devs_simulation.hioa.models.AtomicHIOA;
import fr.sorbonne_u.devs_simulation.hioa.models.vars.Value;
import fr.sorbonne_u.devs_simulation.models.events.EventI;
import fr.sorbonne_u.devs_simulation.models.time.Duration;
import fr.sorbonne_u.devs_simulation.models.time.Time;
import fr.sorbonne_u.devs_simulation.simulators.interfaces.AtomicSimulatorI;
import fr.sorbonne_u.devs_simulation.simulators.interfaces.SimulationReportI;
import fr.sorbonne_u.devs_simulation.utils.Pair;
import fr.sorbonne_u.devs_simulation.utils.StandardLogger;

/**
 * Simple periodic model of external ambient relative humidity (%RH) over 24h:
 * higher in the morning/night (~80% RH) and lower in the afternoon (~60% RH).
 */
@ModelExportedVariable(name = "externalHumidity", type = Double.class)
public class ExternalHumidityModel
extends		AtomicHIOA
{
	private static final long	serialVersionUID = 1L;
	public static final String	URI = ExternalHumidityModel.class.getSimpleName();
	public static boolean		VERBOSE = false;
	public static boolean		DEBUG = false;

	public static final double	MIN_EXTERNAL_HUMIDITY = 60.0;
	public static final double	MAX_EXTERNAL_HUMIDITY = 80.0;
	public static final double	PERIOD = 24.0;
	protected static final double STEP = 10.0 / 60.0; // 10 minutes in hours

	protected final Duration evaluationStep;

	@ExportedVariable(type = Double.class)
	protected final Value<Double> externalHumidity = new Value<Double>(this);

	public ExternalHumidityModel(
		String uri,
		TimeUnit simulatedTimeUnit,
		AtomicSimulatorI simulationEngine
		) throws Exception
	{
		super(uri, simulatedTimeUnit, simulationEngine);
		this.evaluationStep = new Duration(STEP, simulatedTimeUnit);
		this.getSimulationEngine().setLogger(new StandardLogger());
	}

	protected double computeExternalHumidity(double simulatedTimeInHours)
	{
		double mean = (MIN_EXTERNAL_HUMIDITY + MAX_EXTERNAL_HUMIDITY) / 2.0;
		double amplitude = (MAX_EXTERNAL_HUMIDITY - MIN_EXTERNAL_HUMIDITY) / 2.0;
		return mean + amplitude * Math.cos(2.0 * Math.PI * simulatedTimeInHours / PERIOD);
	}

	@Override
	public boolean useFixpointInitialiseVariables()
	{
		return true;
	}

	@Override
	public Pair<Integer, Integer> fixpointInitialiseVariables()
	{
		if (!this.externalHumidity.isInitialised()) {
			this.externalHumidity.initialise(this.computeExternalHumidity(0.0));
			return new Pair<>(1, 0);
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
		return this.evaluationStep;
	}

	@Override
	public void userDefinedInternalTransition(Duration elapsedTime)
	{
		super.userDefinedInternalTransition(elapsedTime);
		Time t = this.getCurrentStateTime();
		double h = this.computeExternalHumidity(t.getSimulatedTime());
		this.externalHumidity.setNewValue(h, t);
	}

	@Override
	public SimulationReportI getFinalReport()
	{
		return null;
	}
}
