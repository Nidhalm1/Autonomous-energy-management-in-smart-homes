package fr.sorbonne_u.components.hem2026e2.equipments.internetBox.mil;

// Copyright Jacques Malenfant, Sorbonne Universite.
// Jacques.Malenfant@lip6.fr
//
// This software is a computer program whose purpose is to implement a mock-up
// of household energy management system.
//
// This software is governed by the CeCILL-C license under French law and
// abiding by the rules of distribution of free software.  You can use,
// modify and/ or redistribute the software under the terms of the
// CeCILL-C license as circulated by CEA, CNRS and INRIA at the following
// URL "http://www.cecill.info".
//
// As a counterpart to the access to the source code and  rights to copy,
// modify and redistribute granted by the license, users are provided only
// with a limited warranty  and the software's author,  the holder of the
// economic rights,  and the successive licensors  have only  limited
// liability.
//
// In this respect, the user's attention is drawn to the risks associated
// with loading,  using,  modifying and/or developing or reproducing the
// software by the user in light of its specific status of free software,
// that may mean  that it is complicated to manipulate,  and  that  also
// therefore means  that it is reserved for developers  and  experienced
// professionals having in-depth computer knowledge. Users are therefore
// encouraged to load and test the software's suitability as regards their
// requirements in conditions enabling the security of their systems and/or
// data to be ensured and,  more generally, to use and operate it in the
// same conditions as regards security.
//
// The fact that you are presently reading this means that you have had
// knowledge of the CeCILL-C license and that you accept its terms.

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import fr.sorbonne_u.components.hem2026e1.equipments.internetBox.BoxConfigurationI;
import fr.sorbonne_u.components.hem2026e2.equipments.internetBox.mil.events.ResumeBox;
import fr.sorbonne_u.components.hem2026e2.equipments.internetBox.mil.events.SetModeBox;
import fr.sorbonne_u.components.hem2026e2.equipments.internetBox.mil.events.SetModeBox.ModeValue;
import fr.sorbonne_u.components.hem2026e2.equipments.internetBox.mil.events.SuspendBox;
import fr.sorbonne_u.components.hem2026e2.equipments.internetBox.mil.events.SwitchOffBox;
import fr.sorbonne_u.components.hem2026e2.equipments.internetBox.mil.events.SwitchOnBox;
import fr.sorbonne_u.devs_simulation.architectures.Architecture;
import fr.sorbonne_u.devs_simulation.architectures.ArchitectureI;
import fr.sorbonne_u.devs_simulation.exceptions.NeoSim4JavaException;
import fr.sorbonne_u.devs_simulation.hioa.architectures.AtomicHIOA_Descriptor;
import fr.sorbonne_u.devs_simulation.hioa.architectures.CoupledHIOA_Descriptor;
import fr.sorbonne_u.devs_simulation.hioa.models.vars.VariableSink;
import fr.sorbonne_u.devs_simulation.hioa.models.vars.VariableSource;
import fr.sorbonne_u.devs_simulation.models.architectures.AbstractAtomicModelDescriptor;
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

// -----------------------------------------------------------------------------
/**
 * The class <code>RunBoxUnitaryMILSimulation</code> is the main class used to
 * run simulations on the models of the internet box in isolation based on
 * test scenarios.
 *
 * <p><strong>Description</strong></p>
 *
 * <p>
 * The simulation architecture for the internet box contains two atomic
 * models composed under the coupled model {@code BoxCoupledModel}:
 * </p>
 * <ul>
 * <li>{@code BoxElectricityModel}, which receives the events and exports the
 *   intensity of the internet box in the variable {@code currentIntensity};
 *   </li>
 * <li>{@code BoxUnitTesterModel}, which sends the events of the test scenario
 *   and imports this intensity under the name {@code currentBoxIntensity} to
 *   check it.</li>
 * </ul>
 * <p>
 * The test scenario lasts 6 hours. Each event is followed, 15 minutes later,
 * by a step of the tester checking the intensity of the internet box. At the
 * end, the report gives the total energy consumed by the internet box and
 * the number of successful checks, and the end message gives the expected
 * total energy.
 * </p>
 *
 * <p><strong>Implementation Invariants</strong></p>
 *
 * <pre>
 * invariant	{@code true}	// no more invariant
 * </pre>
 *
 * <p><strong>Invariants</strong></p>
 *
 * <pre>
 * invariant	{@code true}	// no more invariant
 * </pre>
 *
 * <p>Based on the hair dryer and heater simulators by Jacques Malenfant.</p>
 *
 * <p>Created on : 2026-12-01</p>
 *
 * @author	Nidhal
 */
public class			RunBoxUnitaryMILSimulation
{
	// -------------------------------------------------------------------------
	// Invariants
	// -------------------------------------------------------------------------

	/**
	 * return true if the static invariants are observed, false otherwise.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code true}	// no precondition.
	 * post	{@code true}	// no postcondition.
	 * </pre>
	 *
	 * @return	true if the invariants are observed, false otherwise.
	 */
	public static boolean	staticInvariants()
	{
		boolean ret = true;
		ret &= BoxSimulationConfigurationI.staticInvariants();
		ret &= BoxElectricityModel.staticInvariants();
		ret &= BoxUnitTesterModel.staticInvariants();
		return ret;
	}

	// -------------------------------------------------------------------------
	// Methods
	// -------------------------------------------------------------------------

	/**
	 * create the simulation architecture, run the classical test scenario and
	 * print the simulation report.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code true}	// no precondition.
	 * post	{@code true}	// no postcondition.
	 * </pre>
	 *
	 * @param args	not used.
	 */
	public static void	main(String[] args)
	{
		staticInvariants();
		Time.setPrintPrecision(4);
		Duration.setPrintPrecision(4);

		try {
			// map that will contain the atomic model descriptors to construct
			// the simulation architecture
			Map<String,AbstractAtomicModelDescriptor> atomicModelDescriptors =
																new HashMap<>();

			// both models are atomic HIOA models (the electricity model
			// exports a variable and the tester imports it), hence we use
			// AtomicHIOA_Descriptor for both
			atomicModelDescriptors.put(
					BoxElectricityModel.URI,
					AtomicHIOA_Descriptor.create(
							BoxElectricityModel.class,
							BoxElectricityModel.URI,
							BoxSimulationConfigurationI.TIME_UNIT,
							null));
			atomicModelDescriptors.put(
					BoxUnitTesterModel.URI,
					AtomicHIOA_Descriptor.create(
							BoxUnitTesterModel.class,
							BoxUnitTesterModel.URI,
							BoxSimulationConfigurationI.TIME_UNIT,
							null));

			// map that will contain the coupled model descriptors to construct
			// the simulation architecture
			Map<String,CoupledModelDescriptor> coupledModelDescriptors =
																new HashMap<>();

			// the set of submodels of the coupled model, given by their URIs
			Set<String> submodels = new HashSet<String>();
			submodels.add(BoxElectricityModel.URI);
			submodels.add(BoxUnitTesterModel.URI);

			// event exchanging connections between exporting and importing
			// models
			Map<EventSource,EventSink[]> connections =
										new HashMap<EventSource,EventSink[]>();

			connections.put(
					new EventSource(BoxUnitTesterModel.URI, SwitchOnBox.class),
					new EventSink[] {
							new EventSink(BoxElectricityModel.URI,
										  SwitchOnBox.class)
					});
			connections.put(
					new EventSource(BoxUnitTesterModel.URI, SwitchOffBox.class),
					new EventSink[] {
							new EventSink(BoxElectricityModel.URI,
										  SwitchOffBox.class)
					});
			connections.put(
					new EventSource(BoxUnitTesterModel.URI, SetModeBox.class),
					new EventSink[] {
							new EventSink(BoxElectricityModel.URI,
										  SetModeBox.class)
					});
			connections.put(
					new EventSource(BoxUnitTesterModel.URI, SuspendBox.class),
					new EventSink[] {
							new EventSink(BoxElectricityModel.URI,
										  SuspendBox.class)
					});
			connections.put(
					new EventSource(BoxUnitTesterModel.URI, ResumeBox.class),
					new EventSink[] {
							new EventSink(BoxElectricityModel.URI,
										  ResumeBox.class)
					});

			// variable bindings between exporting and importing models: the
			// tester imports the intensity of the internet box to check it
			Map<VariableSource,VariableSink[]> bindings =
								new HashMap<VariableSource,VariableSink[]>();
			bindings.put(
				new VariableSource("currentIntensity", Double.class,
								   BoxElectricityModel.URI),
				new VariableSink[] {
					new VariableSink("currentIntensity", Double.class,
									 "currentBoxIntensity", Double.class,
									 BoxUnitTesterModel.URI)
				});

			// coupled model descriptor: an HIOA coupled model requires a
			// CoupledHIOA_Descriptor
			coupledModelDescriptors.put(
					BoxCoupledModel.URI,
					new CoupledHIOA_Descriptor(
							BoxCoupledModel.class,
							BoxCoupledModel.URI,
							submodels,
							null,
							null,
							connections,
							null,
							null,
							null,
							bindings));

			// simulation architecture
			ArchitectureI architecture =
					new Architecture(
							BoxCoupledModel.URI,
							atomicModelDescriptors,
							coupledModelDescriptors,
							BoxSimulationConfigurationI.TIME_UNIT);

			// create the simulator from the simulation architecture
			SimulatorI se = architecture.constructSimulator();

			// -----------------------------------------------------------------
			// Simulation runs
			// -----------------------------------------------------------------

			// Tracing configuration

			BoxElectricityModel.VERBOSE = true;
			BoxElectricityModel.DEBUG = false;
			BoxUnitTesterModel.VERBOSE = false;
			BoxUnitTesterModel.DEBUG = false;

			// this add additional time at each simulation step in
			// standard simulations (useful when debugging)
			SimulationEngine.SIMULATION_STEP_SLEEP_TIME = 0L;

			// run a CLASSICAL simulation scenario
			SimulationScenario classical = classical();
			Map<String, Object> classicalRunParameters =
												new HashMap<String, Object>();
			classical.addToRunParameters(classicalRunParameters);
			se.setSimulationRunParameters(classicalRunParameters);
			Time startTime = classical.getStartTime();
			Duration d = classical.getEndTime().subtract(startTime);
			((Consumer<String>) (m -> { if (m != null) System.out.println(m); }))
											.accept(classical.beginMessage());
			se.doStandAloneSimulation(startTime.getSimulatedTime(),
									  d.getSimulatedDuration());
			SimulationReportI sr = se.getSimulatedModel().getFinalReport();
			System.out.println(sr);
			((Consumer<String>) (m -> { if (m != null) System.out.println(m); }))
											.accept(classical.endMessage());
			System.exit(0);
		} catch (Throwable e) {
			throw new RuntimeException(e) ;
		}
	}

	// -------------------------------------------------------------------------
	// Test scenarios
	// -------------------------------------------------------------------------

	/** the start time in simulated time.									*/
	protected static Time		START_TIME =
				new Time(0.0, BoxSimulationConfigurationI.TIME_UNIT);
	/** the end time in simulated time.										*/
	protected static Time		END_TIME =
				new Time(6.0, BoxSimulationConfigurationI.TIME_UNIT);
	/** delay between an event and the check of its effect.					*/
	protected static Duration	CHECK_DELAY =
				new Duration(0.25, BoxSimulationConfigurationI.TIME_UNIT);

	/**
	 * create a simulation step of the tester sending the events returned by
	 * {@code events} at time {@code t}.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code t != null}
	 * pre	{@code event != null}
	 * post	{@code return != null}
	 * </pre>
	 *
	 * @param t		time at which the event is sent.
	 * @param event	the event to be sent.
	 * @return		the simulation step.
	 */
	protected static SimulationStep	eventStep(Time t, EventI event)
	{
		assert	t != null :
				new NeoSim4JavaException("Precondition violation: t != null");
		assert	event != null :
				new NeoSim4JavaException(
						"Precondition violation: event != null");

		return new SimulationStep(
						BoxUnitTesterModel.URI,
						t,
						(m, time) -> {
							ArrayList<EventI> ret = new ArrayList<>();
							ret.add(event);
							return ret;
						},
						(m, time) -> {});
	}

	/**
	 * create a simulation step of the tester checking, at time {@code t},
	 * that the intensity of the internet box is {@code expected}; the step
	 * sends no event.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code t != null}
	 * pre	{@code expected >= 0.0}
	 * pre	{@code description != null}
	 * post	{@code return != null}
	 * </pre>
	 *
	 * @param t				time at which the check is done.
	 * @param expected		the intensity in amperes that the internet box must have.
	 * @param description	description of the expected situation, for the log.
	 * @return				the simulation step.
	 */
	protected static SimulationStep	checkStep(
		Time t,
		double expected,
		String description
		)
	{
		assert	t != null :
				new NeoSim4JavaException("Precondition violation: t != null");
		assert	expected >= 0.0 :
				new NeoSim4JavaException(
						"Precondition violation: expected >= 0.0");
		assert	description != null :
				new NeoSim4JavaException(
						"Precondition violation: description != null");

		return new SimulationStep(
						BoxUnitTesterModel.URI,
						t,
						(m, time) -> null,
						(m, time) -> ((BoxUnitTesterModel)m).
										checkIntensity(expected, description));
	}

	/**
	 * standard simulation scenario, see the Gherkin specification in the
	 * begin message.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code BoxSimulationConfigurationI.TIME_UNIT.equals(TimeUnit.HOURS)}
	 * post	{@code return != null}
	 * </pre>
	 *
	 * @return	the classical simulation scenario.
	 * @throws NeoSim4JavaException	<i>to do</i>.
	 */
	protected static SimulationScenario	classical() throws NeoSim4JavaException
	{
		assert	BoxSimulationConfigurationI.TIME_UNIT.equals(TimeUnit.HOURS) :
				new NeoSim4JavaException(
						"BoxSimulationConfigurationI.TIME_UNIT."
						+ "equals(TimeUnit.HOURS)");

		// times at which events occur during the simulation
		Time switchOnTime = START_TIME.add(new Duration(0.5, TimeUnit.HOURS));
		Time setMode3Time = START_TIME.add(new Duration(1.0, TimeUnit.HOURS));
		Time suspendTime = START_TIME.add(new Duration(2.0, TimeUnit.HOURS));
		Time resumeTime = START_TIME.add(new Duration(3.0, TimeUnit.HOURS));
		Time setMode1Time = START_TIME.add(new Duration(4.0, TimeUnit.HOURS));
		Time switchOffTime = START_TIME.add(new Duration(5.0, TimeUnit.HOURS));

		// expected intensities, computed from the step 1 constants
		int defaultMode = BoxConfigurationI.DEFAULT_MODE;
		int minMode = BoxConfigurationI.MIN_MODE;
		int maxMode = BoxConfigurationI.MAX_MODE;
		double defaultIntensity =
					BoxUnitTesterModel.expectedIntensity(defaultMode);
		double minIntensity = BoxUnitTesterModel.expectedIntensity(minMode);
		double maxIntensity = BoxUnitTesterModel.expectedIntensity(maxMode);

		// expected total energy in wh, computed from the step 1 constants
		double p1 = BoxConfigurationI.modePower(minMode).getData();
		double pDefault = BoxConfigurationI.modePower(defaultMode).getData();
		double p3 = BoxConfigurationI.modePower(maxMode).getData();
		double expectedWh =
				pDefault * setMode3Time.subtract(switchOnTime).
													getSimulatedDuration()
				+ p3 * suspendTime.subtract(setMode3Time).
													getSimulatedDuration()
				+ p1 * resumeTime.subtract(suspendTime).getSimulatedDuration()
				+ p3 * setMode1Time.subtract(resumeTime).
													getSimulatedDuration()
				+ p1 * switchOffTime.subtract(setMode1Time).
													getSimulatedDuration();

		return new SimulationScenario(
			"-----------------------------------------------------\n" +
			"Classical\n\n" +
			"  Gherkin specification\n\n" +
			"    Feature: internet box operation\n\n" +
			"      Scenario: internet box switched on\n" +
			"        Given an internet box that is off\n" +
			"        When it is switched on at 0.5 h\n" +
			"        Then it is on in mode " + defaultMode + " (WIFI)\n" +
			"      Scenario: internet box set in mode " + maxMode + "\n" +
			"        Given an internet box that is on\n" +
			"        When its mode is set to " + maxMode + " at 1 h\n" +
			"        Then it is on in mode " + maxMode
										+ " (WIFI_AND_STORAGE)\n" +
			"      Scenario: internet box suspended\n" +
			"        Given an internet box that is on in mode " + maxMode
																	+ "\n" +
			"        When it is suspended at 2 h\n" +
			"        Then it is on in mode " + minMode + " (STANDBY)\n" +
			"      Scenario: internet box resumed\n" +
			"        Given an internet box that is suspended\n" +
			"        When it is resumed at 3 h\n" +
			"        Then it is on in mode " + maxMode + " again\n" +
			"      Scenario: internet box set in mode " + minMode + "\n" +
			"        Given an internet box that is on\n" +
			"        When its mode is set to " + minMode + " at 4 h\n" +
			"        Then it is on in mode " + minMode + " (STANDBY)\n" +
			"      Scenario: internet box switched off\n" +
			"        Given an internet box that is on\n" +
			"        When it is switched off at 5 h\n" +
			"        Then it is off\n\n" +
			"  Each event is checked 15 minutes later by the tester.\n" +
			"-----------------------------------------------------\n",
			"\n-----------------------------------------------------\n" +
			"Expected total consumption in kwh = " + (expectedWh/1000.0)
															+ "\n" +
			"End Classical\n" +
			"-----------------------------------------------------",
			START_TIME,
			END_TIME,
			(ts, simParams) -> {
				// run parameters of the internet box electricity model, taken
				// from the step 1 constants
				simParams.put(
					ModelI.createRunParameterName(
						BoxElectricityModel.URI,
						BoxElectricityModel.MODE_1_POWER_RPNAME),
					BoxConfigurationI.MODE_1_POWER.getData());
				simParams.put(
					ModelI.createRunParameterName(
						BoxElectricityModel.URI,
						BoxElectricityModel.MODE_2_POWER_RPNAME),
					BoxConfigurationI.MODE_2_POWER.getData());
				simParams.put(
					ModelI.createRunParameterName(
						BoxElectricityModel.URI,
						BoxElectricityModel.MODE_3_POWER_RPNAME),
					BoxConfigurationI.MODE_3_POWER.getData());
				simParams.put(
					ModelI.createRunParameterName(
						BoxElectricityModel.URI,
						BoxElectricityModel.TENSION_RPNAME),
					BoxConfigurationI.TENSION.getData());
				// the tester runs this scenario
				simParams.put(
					ModelI.createRunParameterName(
						BoxUnitTesterModel.URI,
						BoxUnitTesterModel.SIMULATION_SCENARIO_RP_NAME),
					ts);
			},
			new SimulationStep[]{
				checkStep(START_TIME.add(CHECK_DELAY), 0.0,
						  "off before being switched on"),
				eventStep(switchOnTime, new SwitchOnBox(switchOnTime)),
				checkStep(switchOnTime.add(CHECK_DELAY), defaultIntensity,
						  "switched on, mode " + defaultMode),
				eventStep(setMode3Time,
						  new SetModeBox(setMode3Time,
										 new ModeValue(maxMode))),
				checkStep(setMode3Time.add(CHECK_DELAY), maxIntensity,
						  "mode " + maxMode),
				eventStep(suspendTime, new SuspendBox(suspendTime)),
				checkStep(suspendTime.add(CHECK_DELAY), minIntensity,
						  "suspended, mode " + minMode),
				eventStep(resumeTime, new ResumeBox(resumeTime)),
				checkStep(resumeTime.add(CHECK_DELAY), maxIntensity,
						  "resumed, back to mode " + maxMode),
				eventStep(setMode1Time,
						  new SetModeBox(setMode1Time,
										 new ModeValue(minMode))),
				checkStep(setMode1Time.add(CHECK_DELAY), minIntensity,
						  "mode " + minMode),
				eventStep(switchOffTime, new SwitchOffBox(switchOffTime)),
				checkStep(switchOffTime.add(CHECK_DELAY), 0.0,
						  "switched off")
			});
	}
}
// -----------------------------------------------------------------------------
