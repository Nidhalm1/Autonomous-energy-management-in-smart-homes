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

import java.util.Map;
import java.util.concurrent.TimeUnit;
import fr.sorbonne_u.components.hem2026e1.equipments.internetBox.BoxConfigurationI;
import fr.sorbonne_u.components.hem2026e2.GlobalReportI;
import fr.sorbonne_u.components.hem2026e2.equipments.internetBox.mil.events.ResumeBox;
import fr.sorbonne_u.components.hem2026e2.equipments.internetBox.mil.events.SetModeBox;
import fr.sorbonne_u.components.hem2026e2.equipments.internetBox.mil.events.SuspendBox;
import fr.sorbonne_u.components.hem2026e2.equipments.internetBox.mil.events.SwitchOffBox;
import fr.sorbonne_u.components.hem2026e2.equipments.internetBox.mil.events.SwitchOnBox;
import fr.sorbonne_u.devs_simulation.exceptions.MissingRunParameterException;
import fr.sorbonne_u.devs_simulation.exceptions.NeoSim4JavaException;
import fr.sorbonne_u.devs_simulation.hioa.annotations.ImportedVariable;
import fr.sorbonne_u.devs_simulation.hioa.annotations.ModelImportedVariable;
import fr.sorbonne_u.devs_simulation.hioa.models.vars.Value;
import fr.sorbonne_u.devs_simulation.models.annotations.ModelExternalEvents;
import fr.sorbonne_u.devs_simulation.models.interfaces.ModelI;
import fr.sorbonne_u.devs_simulation.models.time.Time;
import fr.sorbonne_u.devs_simulation.scenarios.AbstractScenarioBasedAtomicHIOA;
import fr.sorbonne_u.devs_simulation.scenarios.SimulationScenario;
import fr.sorbonne_u.devs_simulation.simulators.interfaces.AtomicSimulatorI;
import fr.sorbonne_u.devs_simulation.simulators.interfaces.SimulationReportI;
import fr.sorbonne_u.exceptions.AssertionChecking;

// -----------------------------------------------------------------------------
/**
 * The class <code>BoxUnitTesterModel</code> implements a unit tester
 * simulation model for the internet box which runs test scenarios.
 *
 * <p><strong>Description</strong></p>
 *
 * <p>
 * The tester sends the user events ({@code SwitchOnBox}, {@code SwitchOffBox}
 * and {@code SetModeBox}) and, in this step 2, also the household energy
 * manager events ({@code SuspendBox} and {@code ResumeBox}).
 * </p>
 * <p>
 * The tester also imports the intensity of the internet box under the name
 * {@code currentBoxIntensity}, so that the steps of a scenario can check it
 * with {@code checkIntensity}. The results of the checks are logged, and
 * counted in the final report of the model (no report when no check has been
 * done, for example in the global simulation).
 * </p>
 *
 * <ul>
 * <li>Imported events: none</li>
 * <li>Exported events:
 *   {@code SwitchOnBox},
 *   {@code SwitchOffBox},
 *   {@code SetModeBox},
 *   {@code SuspendBox},
 *   {@code ResumeBox}</li>
 * <li>Imported variables:
 *   name = {@code currentBoxIntensity}, type = {@code Double}</li>
 * <li>Exported variables: none</li>
 * </ul>
 *
 * <p><strong>Implementation Invariants</strong></p>
 *
 * <pre>
 * invariant	{@code numberOfChecks >= 0}
 * invariant	{@code numberOfFailedChecks >= 0 && numberOfFailedChecks <= numberOfChecks}
 * </pre>
 *
 * <p><strong>Invariants</strong></p>
 *
 * <pre>
 * invariant	{@code URI != null && !URI.isEmpty()}
 * invariant	{@code SIMULATION_SCENARIO_RP_NAME != null && !SIMULATION_SCENARIO_RP_NAME.isEmpty()}
 * invariant	{@code TOLERANCE > 0.0}
 * </pre>
 *
 * <p>Based on the hair dryer and heater simulators by Jacques Malenfant.</p>
 *
 * <p>Created on : 2026-12-01</p>
 *
 * @author	Nidhal
 */
//-----------------------------------------------------------------------------
@ModelExternalEvents(exported = {SwitchOnBox.class,
								 SwitchOffBox.class,
								 SetModeBox.class,
								 SuspendBox.class,
								 ResumeBox.class})
@ModelImportedVariable(name = "currentBoxIntensity", type = Double.class)
//-----------------------------------------------------------------------------
public class			BoxUnitTesterModel
extends		AbstractScenarioBasedAtomicHIOA
{
	// -------------------------------------------------------------------------
	// Constants and variables
	// -------------------------------------------------------------------------

	private static final long	serialVersionUID = 1L;
	/** when true, leaves a trace of the execution of the model.			*/
	public static boolean		VERBOSE = false;
	/** when true, leaves a debugging trace of the execution of the model.	*/
	public static boolean		DEBUG = false;

	/** single model URI.													*/
	public static final String	URI = BoxUnitTesterModel.class.getSimpleName();
	/**	name of the run parameter for the simulation scenario to be
	 *  executed.															*/
	public static final String	SIMULATION_SCENARIO_RP_NAME =
														"SIMULATION_SCENARIO";
	/** tolerance used to compare two intensities.							*/
	public static final double	TOLERANCE = 1.0e-9;

	/** number of intensity checks done during the simulation run.			*/
	protected int				numberOfChecks;
	/** number of intensity checks that failed during the simulation run.	*/
	protected int				numberOfFailedChecks;

	// -------------------------------------------------------------------------
	// HIOA model variables
	// -------------------------------------------------------------------------

	/** current intensity of the internet box in amperes, imported from the
	 *  internet box electricity model.										*/
	@ImportedVariable(type = Double.class)
	protected Value<Double>		currentBoxIntensity;

	// -------------------------------------------------------------------------
	// Invariants
	// -------------------------------------------------------------------------

	/**
	 * return true if the implementation invariants are observed, false
	 * otherwise.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code instance != null}
	 * post	{@code true}	// no postcondition.
	 * </pre>
	 *
	 * @param instance	instance to be tested.
	 * @return			true if the implementation invariants are observed, false otherwise.
	 */
	protected static boolean	implementationInvariants(
		BoxUnitTesterModel instance
		)
	{
		assert	instance != null :
				new NeoSim4JavaException(
						"Precondition violation: instance != null");

		boolean ret = true;
		ret &= AssertionChecking.checkImplementationInvariant(
				instance.numberOfChecks >= 0,
				BoxUnitTesterModel.class,
				instance,
				"numberOfChecks >= 0");
		ret &= AssertionChecking.checkImplementationInvariant(
				instance.numberOfFailedChecks >= 0 &&
					instance.numberOfFailedChecks <= instance.numberOfChecks,
				BoxUnitTesterModel.class,
				instance,
				"numberOfFailedChecks >= 0 && "
				+ "numberOfFailedChecks <= numberOfChecks");
		return ret;
	}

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
	 * @return	true if the static invariants are observed, false otherwise.
	 */
	public static boolean	staticInvariants()
	{
		boolean ret = true;
		ret &= AssertionChecking.checkStaticInvariant(
				URI != null && !URI.isEmpty(),
				BoxUnitTesterModel.class,
				"URI != null && !URI.isEmpty()");
		ret &= AssertionChecking.checkStaticInvariant(
				SIMULATION_SCENARIO_RP_NAME != null &&
									!SIMULATION_SCENARIO_RP_NAME.isEmpty(),
				BoxUnitTesterModel.class,
				"SIMULATION_SCENARIO_RP_NAME != null && "
				+ "!SIMULATION_SCENARIO_RP_NAME.isEmpty()");
		ret &= AssertionChecking.checkStaticInvariant(
				TOLERANCE > 0.0,
				BoxUnitTesterModel.class,
				"TOLERANCE > 0.0");
		return ret;
	}

	/**
	 * return true if the invariants are observed, false otherwise.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code instance != null}
	 * post	{@code true}	// no postcondition.
	 * </pre>
	 *
	 * @param instance	instance to be tested.
	 * @return			true if the invariants are observed, false otherwise.
	 */
	protected static boolean	invariants(BoxUnitTesterModel instance)
	{
		assert	instance != null :
				new NeoSim4JavaException(
						"Precondition violation: instance != null");

		boolean ret = true;
		ret &= staticInvariants();
		return ret;
	}

	// -------------------------------------------------------------------------
	// Constructors
	// -------------------------------------------------------------------------

	/**
	 * create an atomic model with the given URI (if null, one will be
	 * generated) and to be run by the given simulator using the given time unit
	 * for its clock.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code uri == null || !uri.isEmpty()}
	 * pre	{@code simulatedTimeUnit != null}
	 * pre	{@code simulationEngine != null && !simulationEngine.isModelSet()}
	 * pre	{@code simulationEngine instanceof AtomicEngine}
	 * post	{@code !isDebugModeOn()}
	 * post	{@code getURI() != null && !getURI().isEmpty()}
	 * post	{@code uri == null || getURI().equals(uri)}
	 * post	{@code getSimulatedTimeUnit().equals(simulatedTimeUnit)}
	 * post	{@code getSimulationEngine().equals(simulationEngine)}
	 * </pre>
	 *
	 * @param uri				unique identifier of the model.
	 * @param simulatedTimeUnit	time unit used for the simulation clock.
	 * @param simulationEngine	simulation engine enacting the model.
	 */
	public				BoxUnitTesterModel(
		String uri,
		TimeUnit simulatedTimeUnit,
		AtomicSimulatorI simulationEngine
		)
	{
		// the super constructor sets a standard logger, used to log the
		// results of the checks
		super(uri, simulatedTimeUnit, simulationEngine);

		this.numberOfChecks = 0;
		this.numberOfFailedChecks = 0;

		// Invariant checking
		assert	BoxUnitTesterModel.implementationInvariants(this) :
				new NeoSim4JavaException(
						"Implementation Invariants violation: "
						+ "BoxUnitTesterModel.implementationInvariants(this)");
		assert	BoxUnitTesterModel.invariants(this) :
				new NeoSim4JavaException(
						"Invariants violation: BoxUnitTesterModel."
						+ "invariants(this)");
	}

	// -------------------------------------------------------------------------
	// Methods
	// -------------------------------------------------------------------------

	/**
	 * return the intensity in amperes that the internet box must have in the
	 * mode {@code mode} when it is on, computed from the constants of the
	 * step 1 {@code BoxConfigurationI}.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code mode >= BoxConfigurationI.MIN_MODE && mode <= BoxConfigurationI.MAX_MODE}
	 * post	{@code return > 0.0}
	 * </pre>
	 *
	 * @param mode	a mode of the internet box.
	 * @return		the intensity in amperes of the internet box in the mode {@code mode}.
	 */
	public static double	expectedIntensity(int mode)
	{
		assert	mode >= BoxConfigurationI.MIN_MODE &&
										mode <= BoxConfigurationI.MAX_MODE :
				new NeoSim4JavaException(
						"Precondition violation: mode >= BoxConfigurationI."
						+ "MIN_MODE && mode <= BoxConfigurationI.MAX_MODE");

		return BoxConfigurationI.modePower(mode).getData()
									/ BoxConfigurationI.TENSION.getData();
	}

	/**
	 * check that the current intensity of the internet box is
	 * {@code expected}, log the result and count it.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code expected >= 0.0}
	 * pre	{@code description != null}
	 * pre	{@code currentBoxIntensity != null && currentBoxIntensity.isInitialised()}
	 * post	{@code numberOfChecks == numberOfChecks@pre + 1}
	 * </pre>
	 *
	 * @param expected		the intensity in amperes that the internet box must have now.
	 * @param description	description of the expected situation, for the log.
	 * @return				true if the check succeeded, false otherwise.
	 */
	public boolean		checkIntensity(double expected, String description)
	{
		assert	expected >= 0.0 :
				new NeoSim4JavaException(
						"Precondition violation: expected >= 0.0");
		assert	description != null :
				new NeoSim4JavaException(
						"Precondition violation: description != null");
		assert	this.currentBoxIntensity != null &&
								this.currentBoxIntensity.isInitialised() :
				new NeoSim4JavaException(
						"Precondition violation: currentBoxIntensity != null "
						+ "&& currentBoxIntensity.isInitialised()");

		double actual = this.currentBoxIntensity.getValue();
		boolean ok = Math.abs(actual - expected) <= TOLERANCE;
		this.numberOfChecks++;
		if (!ok) {
			this.numberOfFailedChecks++;
		}

		this.logMessage("check at " + this.getCurrentStateTime() + ": "
						+ description + ": intensity = " + actual
						+ " AMPERES, expected = " + expected
						+ " AMPERES -> " + (ok ? "OK" : "WRONG"));

		assert	BoxUnitTesterModel.implementationInvariants(this) :
				new NeoSim4JavaException(
						"BoxUnitTesterModel.implementationInvariants(this)");
		return ok;
	}

	/**
	 * @see fr.sorbonne_u.devs_simulation.hioa.models.AtomicHIOA#initialiseState(fr.sorbonne_u.devs_simulation.models.time.Time)
	 */
	@Override
	public void			initialiseState(Time initialTime)
	{
		this.numberOfChecks = 0;
		this.numberOfFailedChecks = 0;

		super.initialiseState(initialTime);

		if (VERBOSE) {
			this.logMessage("simulation begins.");
		}
	}

	/**
	 * @see fr.sorbonne_u.devs_simulation.models.interfaces.ModelI#setSimulationRunParameters(java.util.Map)
	 */
	@Override
	public void			setSimulationRunParameters(
		Map<String, Object> simParams
		) throws MissingRunParameterException
	{
		String testScenarioName =
				ModelI.createRunParameterName(this.getURI(),
											  SIMULATION_SCENARIO_RP_NAME);

		// Preconditions checking
		assert	simParams != null :
				new MissingRunParameterException("simParams != null");
		assert	simParams.containsKey(testScenarioName) :
				new MissingRunParameterException(testScenarioName);

		this.setSimulationScenario((SimulationScenario)
										simParams.get(testScenarioName));
	}

	// -------------------------------------------------------------------------
	// Optional DEVS simulation protocol: simulation report
	// -------------------------------------------------------------------------

	/**
	 * The class <code>BoxUnitTesterReport</code> implements the simulation
	 * report for the <code>BoxUnitTesterModel</code>: it gives the number of
	 * intensity checks done and the number of failed ones.
	 *
	 * <p><strong>Description</strong></p>
	 *
	 * <p><strong>Implementation Invariants</strong></p>
	 *
	 * <pre>
	 * invariant	{@code numberOfChecks >= 0}
	 * invariant	{@code numberOfFailedChecks >= 0 && numberOfFailedChecks <= numberOfChecks}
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
	public static class		BoxUnitTesterReport
	implements	SimulationReportI, GlobalReportI
	{
		private static final long serialVersionUID = 1L;
		/** URI of the model that produced the report.						*/
		protected String	modelURI;
		/** number of intensity checks done.								*/
		protected int		numberOfChecks;
		/** number of intensity checks that failed.							*/
		protected int		numberOfFailedChecks;

		/**
		 * create a report.
		 *
		 * <p><strong>Contract</strong></p>
		 *
		 * <pre>
		 * pre	{@code modelURI != null && !modelURI.isEmpty()}
		 * pre	{@code numberOfChecks >= 0}
		 * pre	{@code numberOfFailedChecks >= 0 && numberOfFailedChecks <= numberOfChecks}
		 * post	{@code getModelURI().equals(modelURI)}
		 * </pre>
		 *
		 * @param modelURI				URI of the model that produced the report.
		 * @param numberOfChecks		number of intensity checks done.
		 * @param numberOfFailedChecks	number of intensity checks that failed.
		 */
		public				BoxUnitTesterReport(
			String modelURI,
			int numberOfChecks,
			int numberOfFailedChecks
			)
		{
			super();

			assert	modelURI != null && !modelURI.isEmpty() :
					new NeoSim4JavaException(
							"Precondition violation: modelURI != null && "
							+ "!modelURI.isEmpty()");
			assert	numberOfChecks >= 0 :
					new NeoSim4JavaException(
							"Precondition violation: numberOfChecks >= 0");
			assert	numberOfFailedChecks >= 0 &&
								numberOfFailedChecks <= numberOfChecks :
					new NeoSim4JavaException(
							"Precondition violation: numberOfFailedChecks >= 0"
							+ " && numberOfFailedChecks <= numberOfChecks");

			this.modelURI = modelURI;
			this.numberOfChecks = numberOfChecks;
			this.numberOfFailedChecks = numberOfFailedChecks;
		}

		/**
		 * @see fr.sorbonne_u.devs_simulation.simulators.interfaces.SimulationReportI#getModelURI()
		 */
		@Override
		public String		getModelURI()
		{
			return this.modelURI;
		}

		/**
		 * @see fr.sorbonne_u.components.hem2026e2.GlobalReportI#printout(java.lang.String)
		 */
		@Override
		public String		printout(String indent)
		{
			StringBuffer ret = new StringBuffer(indent);
			ret.append("---\n");
			ret.append(indent);
			ret.append('|');
			ret.append(this.modelURI);
			ret.append(" report\n");
			ret.append(indent);
			ret.append('|');
			ret.append("intensity checks: ");
			ret.append(this.numberOfChecks - this.numberOfFailedChecks);
			ret.append(" OK, ");
			ret.append(this.numberOfFailedChecks);
			ret.append(" WRONG.\n");
			ret.append(indent);
			ret.append("---\n");
			return ret.toString();
		}

		/**
		 * @see java.lang.Object#toString()
		 */
		@Override
		public String		toString()
		{
			return this.printout("");
		}
	}

	/**
	 * return the report giving the number of checks, or null when no check
	 * has been done (for example in the global simulation).
	 *
	 * @see fr.sorbonne_u.devs_simulation.models.Model#getFinalReport()
	 */
	@Override
	public SimulationReportI	getFinalReport()
	{
		if (this.numberOfChecks == 0) {
			return null;
		}
		return new BoxUnitTesterReport(this.getURI(), this.numberOfChecks,
									   this.numberOfFailedChecks);
	}
}
// -----------------------------------------------------------------------------
