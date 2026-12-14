package fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil;

import java.util.Map;
import java.util.concurrent.TimeUnit;
import fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.events.Dehumidify;
import fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.events.DoNotDehumidify;
import fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.events.SetPowerDehumidifier;
import fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.events.SwitchOffDehumidifier;
import fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.events.SwitchOnDehumidifier;
import fr.sorbonne_u.devs_simulation.exceptions.MissingRunParameterException;
import fr.sorbonne_u.devs_simulation.models.annotations.ModelExternalEvents;
import fr.sorbonne_u.devs_simulation.models.interfaces.ModelI;
import fr.sorbonne_u.devs_simulation.scenarios.AbstractScenarioBasedAtomicModel;
import fr.sorbonne_u.devs_simulation.scenarios.SimulationScenario;
import fr.sorbonne_u.devs_simulation.simulators.interfaces.AtomicSimulatorI;
import fr.sorbonne_u.devs_simulation.simulators.interfaces.SimulationReportI;
import fr.sorbonne_u.devs_simulation.utils.StandardLogger;

@ModelExternalEvents(exported = {
	SwitchOnDehumidifier.class,
	SwitchOffDehumidifier.class,
	Dehumidify.class,
	DoNotDehumidify.class,
	SetPowerDehumidifier.class
})
public class DehumidifierUnitTesterModel
extends		AbstractScenarioBasedAtomicModel
{
	private static final long	serialVersionUID = 1L;
	public static final String	URI = DehumidifierUnitTesterModel.class.getSimpleName();
	public static boolean		VERBOSE = false;
	public static boolean		DEBUG = false;
	public static final String	SIMULATION_SCENARIO_RP_NAME = "SIMULATION_SCENARIO";

	public DehumidifierUnitTesterModel(
		String uri,
		TimeUnit simulatedTimeUnit,
		AtomicSimulatorI simulationEngine
		) throws Exception
	{
		super(uri, simulatedTimeUnit, simulationEngine);
		this.getSimulationEngine().setLogger(new StandardLogger());
	}

	@Override
	public void setSimulationRunParameters(Map<String, Object> simParams)
	throws MissingRunParameterException
	{
		String testScenarioName = ModelI.createRunParameterName(
				this.getURI(), SIMULATION_SCENARIO_RP_NAME);
		assert simParams != null : new MissingRunParameterException("simParams != null");
		assert simParams.containsKey(testScenarioName) :
			new MissingRunParameterException(testScenarioName);
		this.setSimulationScenario((SimulationScenario) simParams.get(testScenarioName));
	}

	@Override
	public SimulationReportI getFinalReport()
	{
		return null;
	}
}
