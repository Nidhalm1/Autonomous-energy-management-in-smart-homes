package fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.events.Dehumidify;
import fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.events.DoNotDehumidify;
import fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.events.SetPowerDehumidifier;
import fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.events.SetPowerDehumidifier.PowerValue;
import fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.events.SwitchOffDehumidifier;
import fr.sorbonne_u.components.hem2026e2.equipments.dehumidifier.mil.events.SwitchOnDehumidifier;
import fr.sorbonne_u.devs_simulation.architectures.Architecture;
import fr.sorbonne_u.devs_simulation.architectures.ArchitectureI;
import fr.sorbonne_u.devs_simulation.exceptions.NeoSim4JavaException;
import fr.sorbonne_u.devs_simulation.hioa.architectures.AtomicHIOA_Descriptor;
import fr.sorbonne_u.devs_simulation.hioa.architectures.CoupledHIOA_Descriptor;
import fr.sorbonne_u.devs_simulation.hioa.models.vars.VariableSink;
import fr.sorbonne_u.devs_simulation.hioa.models.vars.VariableSource;
import fr.sorbonne_u.devs_simulation.models.architectures.AbstractAtomicModelDescriptor;
import fr.sorbonne_u.devs_simulation.models.architectures.AtomicModelDescriptor;
import fr.sorbonne_u.devs_simulation.models.architectures.CoupledModelDescriptor;
import fr.sorbonne_u.devs_simulation.models.events.EventI;
import fr.sorbonne_u.devs_simulation.models.events.EventSink;
import fr.sorbonne_u.devs_simulation.models.events.EventSource;
import fr.sorbonne_u.devs_simulation.models.interfaces.ModelI;
import fr.sorbonne_u.devs_simulation.models.time.Duration;
import fr.sorbonne_u.devs_simulation.models.time.Time;
import fr.sorbonne_u.devs_simulation.scenarios.SimulationScenario;
import fr.sorbonne_u.devs_simulation.scenarios.SimulationStep;
import fr.sorbonne_u.devs_simulation.simulators.SimulationEngine;
import fr.sorbonne_u.devs_simulation.simulators.interfaces.SimulationReportI;
import fr.sorbonne_u.devs_simulation.simulators.interfaces.SimulatorI;

public class RunDehumidifierUnitaryMILSimulation
{
	public static void main(String[] args)
	{
		assert DehumidifierSimulationConfigurationI.staticInvariants();
		Time.setPrintPrecision(4);
		Duration.setPrintPrecision(4);

		try {
			Map<String, AbstractAtomicModelDescriptor> atomicModelDescriptors = new HashMap<>();
			atomicModelDescriptors.put(
					DehumidifierElectricityModel.URI,
					AtomicHIOA_Descriptor.create(
							DehumidifierElectricityModel.class,
							DehumidifierElectricityModel.URI,
							DehumidifierSimulationConfigurationI.TIME_UNIT,
							null));
			atomicModelDescriptors.put(
					DehumidifierHumidityModel.URI,
					AtomicHIOA_Descriptor.create(
							DehumidifierHumidityModel.class,
							DehumidifierHumidityModel.URI,
							DehumidifierSimulationConfigurationI.TIME_UNIT,
							null));
			atomicModelDescriptors.put(
					ExternalHumidityModel.URI,
					AtomicHIOA_Descriptor.create(
							ExternalHumidityModel.class,
							ExternalHumidityModel.URI,
							DehumidifierSimulationConfigurationI.TIME_UNIT,
							null));
			atomicModelDescriptors.put(
					DehumidifierUnitTesterModel.URI,
					AtomicModelDescriptor.create(
							DehumidifierUnitTesterModel.class,
							DehumidifierUnitTesterModel.URI,
							DehumidifierSimulationConfigurationI.TIME_UNIT,
							null));

			Set<String> submodels = new HashSet<>();
			submodels.add(DehumidifierElectricityModel.URI);
			submodels.add(DehumidifierHumidityModel.URI);
			submodels.add(ExternalHumidityModel.URI);
			submodels.add(DehumidifierUnitTesterModel.URI);

			Map<EventSource, EventSink[]> connections = new HashMap<>();
			connections.put(
					new EventSource(DehumidifierUnitTesterModel.URI, SwitchOnDehumidifier.class),
					new EventSink[] {
							new EventSink(DehumidifierElectricityModel.URI, SwitchOnDehumidifier.class)
					});
			connections.put(
					new EventSource(DehumidifierUnitTesterModel.URI, SwitchOffDehumidifier.class),
					new EventSink[] {
							new EventSink(DehumidifierElectricityModel.URI, SwitchOffDehumidifier.class),
							new EventSink(DehumidifierHumidityModel.URI, SwitchOffDehumidifier.class)
					});
			connections.put(
					new EventSource(DehumidifierUnitTesterModel.URI, Dehumidify.class),
					new EventSink[] {
							new EventSink(DehumidifierElectricityModel.URI, Dehumidify.class),
							new EventSink(DehumidifierHumidityModel.URI, Dehumidify.class)
					});
			connections.put(
					new EventSource(DehumidifierUnitTesterModel.URI, DoNotDehumidify.class),
					new EventSink[] {
							new EventSink(DehumidifierElectricityModel.URI, DoNotDehumidify.class),
							new EventSink(DehumidifierHumidityModel.URI, DoNotDehumidify.class)
					});
			connections.put(
					new EventSource(DehumidifierUnitTesterModel.URI, SetPowerDehumidifier.class),
					new EventSink[] {
							new EventSink(DehumidifierElectricityModel.URI, SetPowerDehumidifier.class)
					});

			Map<VariableSource, VariableSink[]> bindings = new HashMap<>();
			bindings.put(
					new VariableSource("currentDehumidifyingPower", Double.class,
									   DehumidifierElectricityModel.URI),
					new VariableSink[] {
							new VariableSink("currentDehumidifyingPower", Double.class,
											 DehumidifierHumidityModel.URI)
					});
			bindings.put(
					new VariableSource("externalHumidity", Double.class,
									   ExternalHumidityModel.URI),
					new VariableSink[] {
							new VariableSink("externalHumidity", Double.class,
											 DehumidifierHumidityModel.URI)
					});

			Map<String, CoupledModelDescriptor> coupledModelDescriptors = new HashMap<>();
			coupledModelDescriptors.put(
					DehumidifierCoupledModel.URI,
					new CoupledHIOA_Descriptor(
							DehumidifierCoupledModel.class,
							DehumidifierCoupledModel.URI,
							submodels,
							null, null, connections,
							null, null, null, bindings));

			ArchitectureI architecture = new Architecture(
					DehumidifierCoupledModel.URI,
					atomicModelDescriptors,
					coupledModelDescriptors,
					DehumidifierSimulationConfigurationI.TIME_UNIT);

			SimulatorI se = architecture.constructSimulator();
			SimulationEngine.SIMULATION_STEP_SLEEP_TIME = 0L;

			DehumidifierElectricityModel.VERBOSE = true;
			DehumidifierHumidityModel.VERBOSE = false;

			SimulationScenario scenario = classical();
			System.out.println(scenario.beginMessage());
			Map<String, Object> runParams = new HashMap<>();
			scenario.addToRunParameters(runParams);
			se.setSimulationRunParameters(runParams);
			Time start = scenario.getStartTime();
			Duration d = scenario.getEndTime().subtract(start);
			se.doStandAloneSimulation(start.getSimulatedTime(), d.getSimulatedDuration());
			SimulationReportI report = se.getFinalReport();
			System.out.println(report);
			System.out.println(scenario.endMessage());
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	protected static SimulationScenario classical() throws NeoSim4JavaException
	{
		Time t0 = new Time(0.0, DehumidifierSimulationConfigurationI.TIME_UNIT);
		Time tEnd = new Time(10.0, DehumidifierSimulationConfigurationI.TIME_UNIT);

		return new SimulationScenario(
			"-----------------------------------------------------\n" +
			"Dehumidifier Unitary MIL Simulation (10h)\n" +
			"  1h: SwitchOn (10 W standby)\n" +
			"  2h: Dehumidify at 660 W\n" +
			"  5h: SetPower to 330 W\n" +
			"  7h: DoNotDehumidify (10 W standby)\n" +
			"  9h: SwitchOff (0 W)\n" +
			"-----------------------------------------------------\n",
			"\n-----------------------------------------------------\n" +
			"Expected total consumption = 1*0.01 + 3*0.66 + 2*0.33 + 2*0.01 = 2.67 kWh\n" +
			"-----------------------------------------------------",
			t0, tEnd,
			(scenario, simParams) -> {
				simParams.put(
						ModelI.createRunParameterName(
								DehumidifierUnitTesterModel.URI,
								DehumidifierUnitTesterModel.SIMULATION_SCENARIO_RP_NAME),
						scenario);
			},
			new SimulationStep[] {
				new SimulationStep(
						DehumidifierUnitTesterModel.URI,
						new Time(1.0, DehumidifierSimulationConfigurationI.TIME_UNIT),
						(m, t) -> {
							ArrayList<EventI> ret = new ArrayList<>();
							ret.add(new SwitchOnDehumidifier(t));
							return ret;
						},
						(m, t) -> {}),
				new SimulationStep(
						DehumidifierUnitTesterModel.URI,
						new Time(2.0, DehumidifierSimulationConfigurationI.TIME_UNIT),
						(m, t) -> {
							ArrayList<EventI> ret = new ArrayList<>();
							ret.add(new Dehumidify(t));
							return ret;
						},
						(m, t) -> {}),
				new SimulationStep(
						DehumidifierUnitTesterModel.URI,
						new Time(5.0, DehumidifierSimulationConfigurationI.TIME_UNIT),
						(m, t) -> {
							ArrayList<EventI> ret = new ArrayList<>();
							ret.add(new SetPowerDehumidifier(t, new PowerValue(330.0)));
							return ret;
						},
						(m, t) -> {}),
				new SimulationStep(
						DehumidifierUnitTesterModel.URI,
						new Time(7.0, DehumidifierSimulationConfigurationI.TIME_UNIT),
						(m, t) -> {
							ArrayList<EventI> ret = new ArrayList<>();
							ret.add(new DoNotDehumidify(t));
							return ret;
						},
						(m, t) -> {}),
				new SimulationStep(
						DehumidifierUnitTesterModel.URI,
						new Time(9.0, DehumidifierSimulationConfigurationI.TIME_UNIT),
						(m, t) -> {
							ArrayList<EventI> ret = new ArrayList<>();
							ret.add(new SwitchOffDehumidifier(t));
							return ret;
						},
						(m, t) -> {})
			});
	}
}
