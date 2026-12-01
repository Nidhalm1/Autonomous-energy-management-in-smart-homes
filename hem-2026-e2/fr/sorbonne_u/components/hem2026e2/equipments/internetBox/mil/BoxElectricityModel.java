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
import java.util.Map;
import java.util.concurrent.TimeUnit;
import fr.sorbonne_u.alasca.physical_data.MeasurementUnit;
import fr.sorbonne_u.components.hem2026e1.equipments.internetBox.Box.BoxState;
import fr.sorbonne_u.components.hem2026e1.equipments.internetBox.BoxConfigurationI;
import fr.sorbonne_u.components.hem2026e1.equipments.meter.ElectricMeterConfigurationI;
import fr.sorbonne_u.components.hem2026e1.equipments.meter.ElectricMeterImplementationI;
import fr.sorbonne_u.components.hem2026e2.GlobalReportI;
import fr.sorbonne_u.components.hem2026e2.equipments.internetBox.mil.events.AbstractBoxEvent;
import fr.sorbonne_u.components.hem2026e2.equipments.internetBox.mil.events.ResumeBox;
import fr.sorbonne_u.components.hem2026e2.equipments.internetBox.mil.events.SetModeBox;
import fr.sorbonne_u.components.hem2026e2.equipments.internetBox.mil.events.SuspendBox;
import fr.sorbonne_u.components.hem2026e2.equipments.internetBox.mil.events.SwitchOffBox;
import fr.sorbonne_u.components.hem2026e2.equipments.internetBox.mil.events.SwitchOnBox;
import fr.sorbonne_u.components.hem2026e2.utils.Electricity;
import fr.sorbonne_u.devs_simulation.exceptions.MissingRunParameterException;
import fr.sorbonne_u.devs_simulation.exceptions.NeoSim4JavaException;
import fr.sorbonne_u.devs_simulation.hioa.annotations.ExportedVariable;
import fr.sorbonne_u.devs_simulation.hioa.annotations.ModelExportedVariable;
import fr.sorbonne_u.devs_simulation.hioa.models.AtomicHIOA;
import fr.sorbonne_u.devs_simulation.hioa.models.vars.Value;
import fr.sorbonne_u.devs_simulation.models.annotations.ModelExternalEvents;
import fr.sorbonne_u.devs_simulation.models.events.EventI;
import fr.sorbonne_u.devs_simulation.models.interfaces.ModelI;
import fr.sorbonne_u.devs_simulation.models.time.Duration;
import fr.sorbonne_u.devs_simulation.models.time.Time;
import fr.sorbonne_u.devs_simulation.simulators.interfaces.AtomicSimulatorI;
import fr.sorbonne_u.devs_simulation.simulators.interfaces.SimulationReportI;
import fr.sorbonne_u.devs_simulation.utils.StandardLogger;
import fr.sorbonne_u.exceptions.AssertionChecking;

// -----------------------------------------------------------------------------
/**
 * The class <code>BoxElectricityModel</code> defines a MIL model of the
 * electricity consumption of the internet box.
 *
 * <p><strong>Description</strong></p>
 *
 * <p>
 * The internet box is a simple appliance (type "S"): its power depends only on
 * its mode. It can be switched on and off by the user and, when it is on, it
 * is in one of three modes: 1 = STANDBY, 2 = WIFI and 3 = WIFI_AND_STORAGE.
 * When switched on, it starts in {@code BoxConfigurationI.DEFAULT_MODE}. The
 * household energy manager can suspend it (it remembers its mode and goes to
 * mode 1) and resume it (it goes back to the remembered mode). If the user
 * changes the mode while the box is suspended, the box stays in mode 1 and
 * the new mode will be used when it is resumed.
 * </p>
 * <p>
 * The electricity consumption is represented as an intensity in amperes (the
 * power unit of the electric meter): the power of the current mode divided by
 * the tension when the box is on, and 0.0 when it is off. This variable is
 * exported towards the electric meter MIL model to be summed up with the
 * consumptions of the other appliances.
 * </p>
 * <p>
 * The model only has external transitions, upon the reception of the events
 * below. When several box events arrive at the same time, they are executed
 * in their priority order (see {@code AbstractBoxEvent}).
 * </p>
 *
 * <ul>
 * <li>Imported events:
 *   {@code SwitchOnBox},
 *   {@code SwitchOffBox},
 *   {@code SetModeBox},
 *   {@code SuspendBox},
 *   {@code ResumeBox}</li>
 * <li>Exported events: none</li>
 * <li>Imported variables: none</li>
 * <li>Exported variables:
 *   name = {@code currentIntensity}, type = {@code Double}</li>
 * </ul>
 *
 * <p><strong>Implementation Invariants</strong></p>
 *
 * <pre>
 * invariant	{@code mode1Power > 0.0 && mode1Power < mode2Power && mode2Power < mode3Power}
 * invariant	{@code tension > 0.0}
 * invariant	{@code totalConsumption >= 0.0}
 * invariant	{@code currentState != null}
 * invariant	{@code currentMode >= BoxConfigurationI.MIN_MODE && currentMode <= BoxConfigurationI.MAX_MODE}
 * invariant	{@code modeBeforeSuspension >= BoxConfigurationI.MIN_MODE && modeBeforeSuspension <= BoxConfigurationI.MAX_MODE}
 * invariant	{@code !suspended || currentState == BoxState.ON && currentMode == BoxConfigurationI.MIN_MODE}
 * invariant	{@code !currentIntensity.isInitialised() || currentIntensity.getValue() >= 0.0}
 * </pre>
 *
 * <p><strong>Invariants</strong></p>
 *
 * <pre>
 * invariant	{@code URI != null && !URI.isEmpty()}
 * invariant	{@code MODE_1_POWER_RPNAME != null && !MODE_1_POWER_RPNAME.isEmpty()}
 * invariant	{@code MODE_2_POWER_RPNAME != null && !MODE_2_POWER_RPNAME.isEmpty()}
 * invariant	{@code MODE_3_POWER_RPNAME != null && !MODE_3_POWER_RPNAME.isEmpty()}
 * invariant	{@code TENSION_RPNAME != null && !TENSION_RPNAME.isEmpty()}
 * </pre>
 *
 * <p>Based on the hair dryer and heater simulators by Jacques Malenfant.</p>
 *
 * <p>Created on : 2026-12-01</p>
 *
 * @author	Nidhal
 */
//-----------------------------------------------------------------------------
@ModelExternalEvents(imported = {SwitchOnBox.class,
								 SwitchOffBox.class,
								 SetModeBox.class,
								 SuspendBox.class,
								 ResumeBox.class})
@ModelExportedVariable(name = "currentIntensity", type = Double.class)
//-----------------------------------------------------------------------------
public class			BoxElectricityModel
extends		AtomicHIOA
implements	BoxOperationI
{
	// -------------------------------------------------------------------------
	// Constants and variables
	// -------------------------------------------------------------------------

	private static final long		serialVersionUID = 1L;
	/** when true, leaves a trace of the execution of the model.			*/
	public static boolean			VERBOSE = true;
	/** when true, leaves a debugging trace of the execution of the model.	*/
	public static boolean			DEBUG = false;

	/** URI for an instance model; works as long as only one instance is
	 *  created.															*/
	public static final String		URI = BoxElectricityModel.class.
																getSimpleName();

	/** current state (OFF, ON) of the internet box.						*/
	protected BoxState				currentState;
	/** current mode of the internet box; it is 1 (STANDBY) when the box
	 *  is suspended.														*/
	protected int					currentMode;
	/** true if the internet box has been suspended by the household energy
	 *  manager and not resumed yet.										*/
	protected boolean				suspended;
	/** mode to be used when the internet box is resumed.					*/
	protected int					modeBeforeSuspension;

	/** power of the internet box in mode 1 (STANDBY) in watts.				*/
	protected double				mode1Power;
	/** power of the internet box in mode 2 (WIFI) in watts.				*/
	protected double				mode2Power;
	/** power of the internet box in mode 3 (WIFI_AND_STORAGE) in watts.	*/
	protected double				mode3Power;
	/** tension of the internet box in volts.								*/
	protected double				tension;

	/** total consumption of the internet box during the simulation in
	 *  kwh.																*/
	protected double				totalConsumption;

	// -------------------------------------------------------------------------
	// HIOA model variables
	// -------------------------------------------------------------------------

	/** current intensity in the power unit defined by the electric meter
	 *  (amperes).															*/
	@ExportedVariable(type = Double.class)
	protected final Value<Double>	currentIntensity = new Value<Double>(this);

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
		BoxElectricityModel instance
		)
	{
		assert	instance != null :
				new NeoSim4JavaException("Precondition violation: "
						+ "instance != null");

		boolean ret = true;
		ret &= AssertionChecking.checkImplementationInvariant(
				instance.mode1Power > 0.0 &&
					instance.mode1Power < instance.mode2Power &&
					instance.mode2Power < instance.mode3Power,
				BoxElectricityModel.class,
				instance,
				"mode1Power > 0.0 && mode1Power < mode2Power && "
				+ "mode2Power < mode3Power");
		ret &= AssertionChecking.checkImplementationInvariant(
				instance.tension > 0.0,
				BoxElectricityModel.class,
				instance,
				"tension > 0.0");
		ret &= AssertionChecking.checkImplementationInvariant(
				instance.totalConsumption >= 0.0,
				BoxElectricityModel.class,
				instance,
				"totalConsumption >= 0.0");
		ret &= AssertionChecking.checkImplementationInvariant(
				instance.currentState != null,
				BoxElectricityModel.class,
				instance,
				"currentState != null");
		ret &= AssertionChecking.checkImplementationInvariant(
				instance.currentMode >= BoxConfigurationI.MIN_MODE &&
					instance.currentMode <= BoxConfigurationI.MAX_MODE,
				BoxElectricityModel.class,
				instance,
				"currentMode >= BoxConfigurationI.MIN_MODE && "
				+ "currentMode <= BoxConfigurationI.MAX_MODE");
		ret &= AssertionChecking.checkImplementationInvariant(
				instance.modeBeforeSuspension >= BoxConfigurationI.MIN_MODE &&
					instance.modeBeforeSuspension <= BoxConfigurationI.MAX_MODE,
				BoxElectricityModel.class,
				instance,
				"modeBeforeSuspension >= BoxConfigurationI.MIN_MODE && "
				+ "modeBeforeSuspension <= BoxConfigurationI.MAX_MODE");
		ret &= AssertionChecking.checkImplementationInvariant(
				!instance.suspended ||
					instance.currentState == BoxState.ON &&
						instance.currentMode == BoxConfigurationI.MIN_MODE,
				BoxElectricityModel.class,
				instance,
				"!suspended || currentState == BoxState.ON && "
				+ "currentMode == BoxConfigurationI.MIN_MODE");
		ret &= AssertionChecking.checkImplementationInvariant(
				!instance.currentIntensity.isInitialised() ||
									instance.currentIntensity.getValue() >= 0.0,
				BoxElectricityModel.class,
				instance,
				"!currentIntensity.isInitialised() || "
				+ "currentIntensity.getValue() >= 0.0");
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
		ret &= BoxSimulationConfigurationI.staticInvariants();
		ret &= AssertionChecking.checkStaticInvariant(
				URI != null && !URI.isEmpty(),
				BoxElectricityModel.class,
				"URI != null && !URI.isEmpty()");
		ret &= AssertionChecking.checkStaticInvariant(
				MODE_1_POWER_RPNAME != null && !MODE_1_POWER_RPNAME.isEmpty(),
				BoxElectricityModel.class,
				"MODE_1_POWER_RPNAME != null && !MODE_1_POWER_RPNAME.isEmpty()");
		ret &= AssertionChecking.checkStaticInvariant(
				MODE_2_POWER_RPNAME != null && !MODE_2_POWER_RPNAME.isEmpty(),
				BoxElectricityModel.class,
				"MODE_2_POWER_RPNAME != null && !MODE_2_POWER_RPNAME.isEmpty()");
		ret &= AssertionChecking.checkStaticInvariant(
				MODE_3_POWER_RPNAME != null && !MODE_3_POWER_RPNAME.isEmpty(),
				BoxElectricityModel.class,
				"MODE_3_POWER_RPNAME != null && !MODE_3_POWER_RPNAME.isEmpty()");
		ret &= AssertionChecking.checkStaticInvariant(
				TENSION_RPNAME != null && !TENSION_RPNAME.isEmpty(),
				BoxElectricityModel.class,
				"TENSION_RPNAME != null && !TENSION_RPNAME.isEmpty()");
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
	protected static boolean	invariants(BoxElectricityModel instance)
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
	 * create an internet box MIL model instance; the powers of the modes
	 * and the tension are the ones of the step 1 {@code BoxConfigurationI},
	 * unless they are changed by run parameters.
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
	 * @param uri				URI of the model.
	 * @param simulatedTimeUnit	time unit used for the simulation time.
	 * @param simulationEngine	simulation engine to which the model is attached.
	 * @throws Exception		<i>to do</i>.
	 */
	public				BoxElectricityModel(
		String uri,
		TimeUnit simulatedTimeUnit,
		AtomicSimulatorI simulationEngine
		) throws Exception
	{
		super(uri, simulatedTimeUnit, simulationEngine);

		this.currentState = BoxState.OFF;
		this.currentMode = BoxConfigurationI.DEFAULT_MODE;
		this.suspended = false;
		this.modeBeforeSuspension = BoxConfigurationI.DEFAULT_MODE;
		this.mode1Power = BoxConfigurationI.MODE_1_POWER.getData();
		this.mode2Power = BoxConfigurationI.MODE_2_POWER.getData();
		this.mode3Power = BoxConfigurationI.MODE_3_POWER.getData();
		this.tension = BoxConfigurationI.TENSION.getData();
		this.totalConsumption = 0.0;

		this.getSimulationEngine().setLogger(new StandardLogger());

		assert	BoxElectricityModel.implementationInvariants(this) :
				new NeoSim4JavaException(
						"BoxElectricityModel.implementationInvariants(this)");
		assert	BoxElectricityModel.invariants(this) :
				new NeoSim4JavaException("BoxElectricityModel.invariants(this)");
	}

	// -------------------------------------------------------------------------
	// Methods
	// -------------------------------------------------------------------------

	/**
	 * return the current state of the internet box.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code true}	// no precondition.
	 * post	{@code return != null}
	 * </pre>
	 *
	 * @return	the current state of the internet box.
	 */
	public BoxState		getState()
	{
		return this.currentState;
	}

	/**
	 * return the current mode of the internet box (1 when suspended).
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code true}	// no precondition.
	 * post	{@code return >= BoxConfigurationI.MIN_MODE && return <= BoxConfigurationI.MAX_MODE}
	 * </pre>
	 *
	 * @return	the current mode of the internet box.
	 */
	public int			getMode()
	{
		return this.currentMode;
	}

	/**
	 * return true if the internet box is suspended.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code true}	// no precondition.
	 * post	{@code true}	// no postcondition.
	 * </pre>
	 *
	 * @return	true if the internet box is suspended.
	 */
	public boolean		isSuspended()
	{
		return this.suspended;
	}

	/**
	 * @see fr.sorbonne_u.components.hem2026e2.equipments.internetBox.mil.BoxOperationI#turnOn(fr.sorbonne_u.devs_simulation.models.time.Time)
	 */
	@Override
	public void			turnOn(Time currentTime)
	{
		assert	currentTime != null :
				new NeoSim4JavaException(
						"Precondition violation: currentTime != null");

		// a SwitchOnBox event has an effect only when the box is off
		if (this.currentState == BoxState.OFF) {
			this.currentState = BoxState.ON;
			this.currentMode = BoxConfigurationI.DEFAULT_MODE;
			this.suspended = false;
			this.modeBeforeSuspension = BoxConfigurationI.DEFAULT_MODE;
			this.setNewIntensity(currentTime);
		}
	}

	/**
	 * @see fr.sorbonne_u.components.hem2026e2.equipments.internetBox.mil.BoxOperationI#turnOff(fr.sorbonne_u.devs_simulation.models.time.Time)
	 */
	@Override
	public void			turnOff(Time currentTime)
	{
		assert	currentTime != null :
				new NeoSim4JavaException(
						"Precondition violation: currentTime != null");

		// a SwitchOffBox event has an effect only when the box is on
		if (this.currentState == BoxState.ON) {
			if (this.suspended) {
				// the box keeps its mode when it is off, as in step 1
				this.currentMode = this.modeBeforeSuspension;
				this.suspended = false;
			}
			this.currentState = BoxState.OFF;
			this.setNewIntensity(currentTime);
		}
	}

	/**
	 * @see fr.sorbonne_u.components.hem2026e2.equipments.internetBox.mil.BoxOperationI#setMode(int, fr.sorbonne_u.devs_simulation.models.time.Time)
	 */
	@Override
	public void			setMode(int mode, Time currentTime)
	{
		assert	mode >= BoxConfigurationI.MIN_MODE &&
										mode <= BoxConfigurationI.MAX_MODE :
				new NeoSim4JavaException(
						"Precondition violation: mode >= BoxConfigurationI."
						+ "MIN_MODE && mode <= BoxConfigurationI.MAX_MODE");
		assert	currentTime != null :
				new NeoSim4JavaException(
						"Precondition violation: currentTime != null");
		// as in step 1, the mode can only be set when the box is on
		assert	this.currentState == BoxState.ON :
				new NeoSim4JavaException("currentState == BoxState.ON");

		if (this.suspended) {
			// the box stays in mode 1 until it is resumed
			this.modeBeforeSuspension = mode;
		} else {
			this.currentMode = mode;
			this.setNewIntensity(currentTime);
		}
	}

	/**
	 * @see fr.sorbonne_u.components.hem2026e2.equipments.internetBox.mil.BoxOperationI#suspend(fr.sorbonne_u.devs_simulation.models.time.Time)
	 */
	@Override
	public void			suspend(Time currentTime)
	{
		assert	currentTime != null :
				new NeoSim4JavaException(
						"Precondition violation: currentTime != null");

		// as BoxConnector.suspend() in step 1, nothing happens when the box
		// is off or already suspended
		if (this.currentState == BoxState.ON && !this.suspended) {
			this.modeBeforeSuspension = this.currentMode;
			this.currentMode = BoxConfigurationI.MIN_MODE;
			this.suspended = true;
			this.setNewIntensity(currentTime);
		}
	}

	/**
	 * @see fr.sorbonne_u.components.hem2026e2.equipments.internetBox.mil.BoxOperationI#resume(fr.sorbonne_u.devs_simulation.models.time.Time)
	 */
	@Override
	public void			resume(Time currentTime)
	{
		assert	currentTime != null :
				new NeoSim4JavaException(
						"Precondition violation: currentTime != null");

		// a ResumeBox event has an effect only when the box is suspended
		if (this.suspended) {
			this.currentMode = this.modeBeforeSuspension;
			this.suspended = false;
			this.setNewIntensity(currentTime);
		}
	}

	/**
	 * return the power in watts of the internet box in the mode
	 * {@code mode}.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code mode >= BoxConfigurationI.MIN_MODE && mode <= BoxConfigurationI.MAX_MODE}
	 * post	{@code return > 0.0}
	 * </pre>
	 *
	 * @param mode	a mode of the internet box.
	 * @return		the power in watts of the internet box in the mode {@code mode}.
	 */
	protected double	powerOfMode(int mode)
	{
		assert	mode >= BoxConfigurationI.MIN_MODE &&
										mode <= BoxConfigurationI.MAX_MODE :
				new NeoSim4JavaException(
						"Precondition violation: mode >= BoxConfigurationI."
						+ "MIN_MODE && mode <= BoxConfigurationI.MAX_MODE");

		switch (mode) {
		case 1:		return this.mode1Power;
		case 2:		return this.mode2Power;
		default:	return this.mode3Power;
		}
	}

	/**
	 * set the new intensity at {@code currentTime} given the current state
	 * and the current mode of the internet box.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code currentTime != null}
	 * post	{@code currentState != BoxState.ON || currentIntensity.getValue() == powerOfMode(currentMode)/tension}
	 * post	{@code currentState == BoxState.ON || currentIntensity.getValue() == 0.0}
	 * </pre>
	 *
	 * @param currentTime	time at which the new intensity must be set.
	 */
	protected void		setNewIntensity(Time currentTime)
	{
		assert	currentTime != null :
				new NeoSim4JavaException(
						"Precondition violation: currentTime != null");

		if (this.currentState == BoxState.ON) {
			this.currentIntensity.setNewValue(
						this.powerOfMode(this.currentMode)/this.tension,
						currentTime);
		} else {
			this.currentIntensity.setNewValue(0.0, currentTime);
		}
	}

	/**
	 * add to the total consumption the energy consumed during {@code d} with
	 * the current intensity.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code d != null}
	 * post	{@code totalConsumption >= totalConsumption@pre}
	 * </pre>
	 *
	 * @param d	duration during which the current intensity has been used.
	 */
	protected void		addConsumption(Duration d)
	{
		assert	d != null :
				new NeoSim4JavaException("Precondition violation: d != null");

		if (ElectricMeterImplementationI.POWER_UNIT.equals(
													MeasurementUnit.WATTS)) {
			this.totalConsumption +=
					Electricity.computeConsumption(
								d, this.currentIntensity.getValue());
		} else {
			this.totalConsumption +=
					Electricity.computeConsumption(
								d, this.tension*this.currentIntensity.getValue());
		}
	}

	// -------------------------------------------------------------------------
	// DEVS simulation protocol
	// -------------------------------------------------------------------------

	/**
	 * @see fr.sorbonne_u.devs_simulation.hioa.models.AtomicHIOA#initialiseState(fr.sorbonne_u.devs_simulation.models.time.Time)
	 */
	@Override
	public void			initialiseState(Time startTime)
	{
		super.initialiseState(startTime);

		// initially the internet box is off, in its default mode, not
		// suspended, and it has consumed nothing.
		this.currentState = BoxState.OFF;
		this.currentMode = BoxConfigurationI.DEFAULT_MODE;
		this.suspended = false;
		this.modeBeforeSuspension = BoxConfigurationI.DEFAULT_MODE;
		this.totalConsumption = 0.0;

		if (VERBOSE) {
			this.logMessage("simulation begins.");
		}

		assert	BoxElectricityModel.implementationInvariants(this) :
				new NeoSim4JavaException(
						"BoxElectricityModel.implementationInvariants(this)");
		assert	BoxElectricityModel.invariants(this) :
				new NeoSim4JavaException("BoxElectricityModel.invariants(this)");
	}

	/**
	 * @see fr.sorbonne_u.devs_simulation.hioa.models.interfaces.VariableInitialisationI#initialiseVariables()
	 */
	@Override
	public void			initialiseVariables()
	{
		super.initialiseVariables();

		// initially, the internet box is off, so its intensity is zero.
		this.currentIntensity.initialise(0.0);

		assert	BoxElectricityModel.implementationInvariants(this) :
				new NeoSim4JavaException(
						"BoxElectricityModel.implementationInvariants(this)");
		assert	BoxElectricityModel.invariants(this) :
				new NeoSim4JavaException("BoxElectricityModel.invariants(this)");
	}

	/**
	 * @see fr.sorbonne_u.devs_simulation.models.interfaces.AtomicModelI#output()
	 */
	@Override
	public ArrayList<EventI>	output()
	{
		// the model does not export events.
		return null;
	}

	/**
	 * @see fr.sorbonne_u.devs_simulation.models.interfaces.ModelI#timeAdvance()
	 */
	@Override
	public Duration		timeAdvance()
	{
		// the model has no internal transition, only external ones, hence
		// the time until the next internal transition is always infinity
		return Duration.INFINITY;
	}

	/**
	 * @see fr.sorbonne_u.devs_simulation.models.AtomicModel#userDefinedExternalTransition(fr.sorbonne_u.devs_simulation.models.time.Duration)
	 */
	@Override
	public void			userDefinedExternalTransition(Duration elapsedTime)
	{
		super.userDefinedExternalTransition(elapsedTime);

		// get the vector of currently received external events; when this
		// method is called, there is at least one external event.
		ArrayList<EventI> currentEvents = this.getStoredEventAndReset();
		assert	currentEvents != null && currentEvents.size() > 0 :
				new NeoSim4JavaException(
						"currentEvents != null && currentEvents.size() > 0");

		// the energy consumed since the last transition is computed with the
		// intensity used during this time, so before executing the events.
		this.addConsumption(elapsedTime);

		ArrayList<AbstractBoxEvent> boxEvents = new ArrayList<>();
		for (EventI e : currentEvents) {
			assert	e instanceof AbstractBoxEvent :
					new NeoSim4JavaException(
							e + " is not an event that a BoxElectricityModel"
							+ " can receive and process.");
			boxEvents.add((AbstractBoxEvent) e);
		}
		// when several box events occur at the same time, execute them in
		// their priority order.
		boxEvents.sort((e1, e2) -> e1.hasPriorityOver(e2) ? -1
										: (e2.hasPriorityOver(e1) ? 1 : 0));

		for (AbstractBoxEvent ce : boxEvents) {
			// events have a method execute on to perform their effect on this
			// model
			ce.executeOn(this);

			// Tracing
			if (VERBOSE) {
				StringBuffer message =
						new StringBuffer("external transition on ");
				message.append(ce.toString());
				message.append(" with new intensity ");
				message.append(this.currentIntensity.getValue());
				message.append(" ");
				message.append(ElectricMeterConfigurationI.POWER_UNIT);
				message.append(" (state ");
				message.append(this.currentState);
				message.append(", mode ");
				message.append(this.currentMode);
				message.append(", suspended ");
				message.append(this.suspended);
				message.append(") at ");
				message.append(this.currentIntensity.getTime());
				this.logMessage(message.toString());
			}
		}

		assert	BoxElectricityModel.implementationInvariants(this) :
				new NeoSim4JavaException(
						"BoxElectricityModel.implementationInvariants(this)");
		assert	BoxElectricityModel.invariants(this) :
				new NeoSim4JavaException("BoxElectricityModel.invariants(this)");
	}

	/**
	 * @see fr.sorbonne_u.devs_simulation.hioa.models.AtomicHIOA#endSimulation(fr.sorbonne_u.devs_simulation.models.time.Time)
	 */
	@Override
	public void			endSimulation(Time endTime)
	{
		Duration d = endTime.subtract(this.getCurrentStateTime());
		this.addConsumption(d);

		if (VERBOSE) {
			this.logMessage("simulation ends; total energy consumed = "
							+ this.totalConsumption + " kwh.");
		}
		super.endSimulation(endTime);
	}

	// -------------------------------------------------------------------------
	// Optional DEVS simulation protocol: simulation run parameters
	// -------------------------------------------------------------------------

	/** run parameter name for the power of mode 1 in watts.				*/
	public static final String		MODE_1_POWER_RPNAME = "MODE_1_POWER";
	/** run parameter name for the power of mode 2 in watts.				*/
	public static final String		MODE_2_POWER_RPNAME = "MODE_2_POWER";
	/** run parameter name for the power of mode 3 in watts.				*/
	public static final String		MODE_3_POWER_RPNAME = "MODE_3_POWER";
	/** run parameter name for the tension in volts.						*/
	public static final String		TENSION_RPNAME = "TENSION";

	/**
	 * @see fr.sorbonne_u.devs_simulation.models.interfaces.ModelI#setSimulationRunParameters(Map)
	 */
	@Override
	public void			setSimulationRunParameters(
		Map<String, Object> simParams
		) throws MissingRunParameterException
	{
		super.setSimulationRunParameters(simParams);

		String mode1Name =
			ModelI.createRunParameterName(getURI(), MODE_1_POWER_RPNAME);
		if (simParams.containsKey(mode1Name)) {
			this.mode1Power = (double) simParams.get(mode1Name);
		}
		String mode2Name =
			ModelI.createRunParameterName(getURI(), MODE_2_POWER_RPNAME);
		if (simParams.containsKey(mode2Name)) {
			this.mode2Power = (double) simParams.get(mode2Name);
		}
		String mode3Name =
			ModelI.createRunParameterName(getURI(), MODE_3_POWER_RPNAME);
		if (simParams.containsKey(mode3Name)) {
			this.mode3Power = (double) simParams.get(mode3Name);
		}
		String tensionName =
				ModelI.createRunParameterName(getURI(), TENSION_RPNAME);
		if (simParams.containsKey(tensionName)) {
			this.tension = (double) simParams.get(tensionName);
		}

		assert	BoxElectricityModel.implementationInvariants(this) :
				new NeoSim4JavaException(
						"BoxElectricityModel.implementationInvariants(this)");
		assert	BoxElectricityModel.invariants(this) :
				new NeoSim4JavaException("BoxElectricityModel.invariants(this)");
	}

	// -------------------------------------------------------------------------
	// Optional DEVS simulation protocol: simulation report
	// -------------------------------------------------------------------------

	/**
	 * The class <code>BoxElectricityReport</code> implements the simulation
	 * report for the <code>BoxElectricityModel</code>: it gives the total
	 * energy consumed by the internet box.
	 *
	 * <p><strong>Description</strong></p>
	 *
	 * <p><strong>Implementation Invariants</strong></p>
	 *
	 * <pre>
	 * invariant	{@code totalConsumption >= 0.0}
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
	public static class		BoxElectricityReport
	implements	SimulationReportI, GlobalReportI
	{
		private static final long serialVersionUID = 1L;
		/** URI of the model that produced the report.						*/
		protected String	modelURI;
		/** total energy consumed by the internet box in kwh.				*/
		protected double	totalConsumption;

		/**
		 * create a report.
		 *
		 * <p><strong>Contract</strong></p>
		 *
		 * <pre>
		 * pre	{@code modelURI != null && !modelURI.isEmpty()}
		 * pre	{@code totalConsumption >= 0.0}
		 * post	{@code getModelURI().equals(modelURI)}
		 * post	{@code getTotalConsumption() == totalConsumption}
		 * </pre>
		 *
		 * @param modelURI			URI of the model that produced the report.
		 * @param totalConsumption	total energy consumed by the internet box in kwh.
		 */
		public				BoxElectricityReport(
			String modelURI,
			double totalConsumption
			)
		{
			super();

			assert	modelURI != null && !modelURI.isEmpty() :
					new NeoSim4JavaException(
							"Precondition violation: modelURI != null && "
							+ "!modelURI.isEmpty()");
			assert	totalConsumption >= 0.0 :
					new NeoSim4JavaException(
							"Precondition violation: totalConsumption >= 0.0");

			this.modelURI = modelURI;
			this.totalConsumption = totalConsumption;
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
		 * return the total energy consumed by the internet box in kwh.
		 *
		 * <p><strong>Contract</strong></p>
		 *
		 * <pre>
		 * pre	{@code true}	// no precondition.
		 * post	{@code return >= 0.0}
		 * </pre>
		 *
		 * @return	the total energy consumed by the internet box in kwh.
		 */
		public double		getTotalConsumption()
		{
			return this.totalConsumption;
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
			ret.append("total consumption in kwh = ");
			ret.append(this.totalConsumption);
			ret.append(".\n");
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
	 * @see fr.sorbonne_u.devs_simulation.models.Model#getFinalReport()
	 */
	@Override
	public SimulationReportI	getFinalReport()
	{
		return new BoxElectricityReport(this.getURI(), this.totalConsumption);
	}
}
// -----------------------------------------------------------------------------
