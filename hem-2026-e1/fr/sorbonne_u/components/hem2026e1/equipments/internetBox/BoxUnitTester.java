package fr.sorbonne_u.components.hem2026e1.equipments.internetBox;

// Copyright Jacques Malenfant, Sorbonne Universite.
// Jacques.Malenfant@lip6.fr
//
// This software is a computer program whose purpose is to provide a basic
// household management systems as an example of a cyber-physical system.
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

import fr.sorbonne_u.components.AbstractComponent;
import fr.sorbonne_u.components.annotations.RequiredInterfaces;
import fr.sorbonne_u.components.exceptions.ComponentShutdownException;
import fr.sorbonne_u.components.exceptions.ComponentStartException;
import fr.sorbonne_u.components.hem2026.bases.AdjustableCI;
import fr.sorbonne_u.components.hem2026e1.CVMIntegrationTest;
import fr.sorbonne_u.components.hem2026e1.equipments.hem.AdjustableOutboundPort;
import fr.sorbonne_u.components.hem2026e1.equipments.hem.BoxConnector;
import fr.sorbonne_u.components.hem2026e1.equipments.internetBox.connections.BoxExternalControlConnector;
import fr.sorbonne_u.components.hem2026e1.equipments.internetBox.connections.BoxExternalControlOutboundPort;
import fr.sorbonne_u.components.hem2026e1.equipments.internetBox.connections.BoxUserConnector;
import fr.sorbonne_u.components.hem2026e1.equipments.internetBox.connections.BoxUserOutboundPort;
import fr.sorbonne_u.components.utils.tests.TestsStatistics;
import fr.sorbonne_u.exceptions.ImplementationInvariantException;
import fr.sorbonne_u.exceptions.AssertionChecking;
import fr.sorbonne_u.exceptions.InvariantException;
import fr.sorbonne_u.exceptions.PreconditionException;
import fr.sorbonne_u.utils.aclocks.AcceleratedClock;
import fr.sorbonne_u.utils.aclocks.ClocksServer;
import fr.sorbonne_u.utils.aclocks.ClocksServerCI;
import fr.sorbonne_u.utils.aclocks.ClocksServerConnector;
import fr.sorbonne_u.utils.aclocks.ClocksServerOutboundPort;
import java.time.Instant;
import java.util.concurrent.TimeUnit;
import fr.sorbonne_u.alasca.physical_data.Measure;
import fr.sorbonne_u.alasca.physical_data.TimedMeasure;

// -----------------------------------------------------------------------------
/**
 * The class <code>BoxUnitTester</code> implements a component performing 
 * unit tests for the class <code>Box</code> as a BCM component.
 *
 * <p><strong>Description</strong></p>
 *
 * <p>
 * The tester uses three outbound ports: one for the user interface, one for
 * the external control interface and one for the generic interface
 * {@code AdjustableCI}; this last one is connected to the external control
 * inbound port of the Box with a {@code BoxConnector}, as the household
 * energy manager will do.
 * </p>
 *
 * <p><strong>Implementation Invariants</strong></p>
 * 
 * <pre>
 * invariant	{@code BoxUserInboundPortURI != null && !BoxUserInboundPortURI.isEmpty()}
 * invariant	{@code BoxExternalControlInboundPortURI != null && !BoxExternalControlInboundPortURI.isEmpty()}
 * </pre>
 * 
 * <p><strong>Invariants</strong></p>
 * 
 * <pre>
 * invariant	{@code X_RELATIVE_POSITION >= 0}
 * invariant	{@code Y_RELATIVE_POSITION >= 0}
 * </pre>
 * 
 * <p>Based on the Heater example by Jacques Malenfant.</p>
 * 
 * <p>Created on : 2026-11-15</p>
 * 
 * @author	Nidhal
 */
@RequiredInterfaces(required={BoxUserCI.class,		// also gives BoxExternalControlCI
							  AdjustableCI.class,
							  ClocksServerCI.class})
public class			BoxUnitTester
extends		AbstractComponent
{
	// -------------------------------------------------------------------------
	// Constants and variables
	// -------------------------------------------------------------------------

	/**	in clock-driven scenario, the delay from the start instant at which
	 *  the Box is switched on.											*/
	public static final int		SWITCH_ON_DELAY = 2;
	/**	in clock-driven scenario, the delay from the start instant at which
	 *  the Box is switched off.											*/
	public static final int		SWITCH_OFF_DELAY = 9;

	/** when true, methods trace their actions.								*/
	public static boolean		VERBOSE = false;
	/** when tracing, x coordinate of the window relative position.			*/
	public static int			X_RELATIVE_POSITION = 0;
	/** when tracing, y coordinate of the window relative position.			*/
	public static int			Y_RELATIVE_POSITION = 0;

	/** true if the component must perform unit tests, otherwise it
	 *  executes integration tests actions.									*/
	protected final boolean		isUnitTest;
	/** URI of the user component interface inbound port.					*/
	protected String			BoxUserInboundPortURI;
	/** URI of the external control component interface inbound port.		*/
	protected String			BoxExternalControlInboundPortURI;

	/** user component interface inbound port.								*/
	protected BoxUserOutboundPort			hop;
	/** external control component interface inbound port.					*/
	protected BoxExternalControlOutboundPort	hecop;
	/** adjustable component interface outbound port, connected to the
	 *  external control inbound port of the Box with a
	 *  {@code BoxConnector} (like the household energy manager).			*/
	protected AdjustableOutboundPort			haop;

	/** collector of test statistics.										*/
	protected TestsStatistics	statistics;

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
	 * pre	{@code ht != null}
	 * post	{@code true}	// no postcondition.
	 * </pre>
	 *
	 * @param ht	instance to be tested.
	 * @return		true if the implementation invariants are observed, false otherwise.
	 */
	protected static boolean	implementationInvariants(BoxUnitTester ht)
	{
		assert	ht != null : new PreconditionException("ht != null");

		boolean ret = true;
		ret &= AssertionChecking.checkImplementationInvariant(
				ht.BoxUserInboundPortURI != null &&
									!ht.BoxUserInboundPortURI.isEmpty(),
				BoxUnitTester.class, ht,
				"ht.BoxUserInboundPortURI != null && "
							+ "!ht.BoxUserInboundPortURI.isEmpty()");
		ret &=AssertionChecking.checkImplementationInvariant(
				ht.BoxExternalControlInboundPortURI != null &&
							!ht.BoxExternalControlInboundPortURI.isEmpty(),
				BoxUnitTester.class, ht,
				"ht.BoxExternalControlInboundPortURI != null &&"
						+ "!ht.BoxExternalControlInboundPortURI.isEmpty()");
		return ret;
	}

	/**
	 * return true if the static invariants are observed, false otherwise.
	 * 
	 * <p><strong>Contract</strong></p>
	 * 
	 * <pre>
	 * post	{@code true}	// no postcondition.
	 * </pre>
	 *
	 * @return	true if the static invariants are observed, false otherwise.
	 */
	public static boolean	staticInvariants()
	{
		boolean ret = true;
		ret &= AssertionChecking.checkStaticInvariant(
				X_RELATIVE_POSITION >= 0,
				BoxUnitTester.class,
				"X_RELATIVE_POSITION >= 0");
		ret &= AssertionChecking.checkStaticInvariant(
				Y_RELATIVE_POSITION >= 0,
				BoxUnitTester.class,
				"Y_RELATIVE_POSITION >= 0");
		return ret;
	}

	/**
	 * return true if the invariants is observed, false otherwise.
	 * 
	 * <p><strong>Contract</strong></p>
	 * 
	 * <pre>
	 * pre	{@code ht != null}
	 * post	{@code true}	// no postcondition.
	 * </pre>
	 *
	 * @param ht	instance to be tested.
	 * @return		true if the invariants are observed, false otherwise.
	 */
	protected static boolean	invariants(BoxUnitTester ht)
	{
		assert	ht != null : new PreconditionException("ht != null");

		boolean ret = true;
		ret &= staticInvariants();
		return ret;
	}

	// -------------------------------------------------------------------------
	// Constructors
	// -------------------------------------------------------------------------

	/**
	 * create a Box test component.
	 * 
	 * <p><strong>Contract</strong></p>
	 * 
	 * <pre>
	 * pre	{@code true}	// no precondition.
	 * post	{@code true}	// no postcondition.
	 * </pre>
	 *
	 * @param isUnitTest	true if the component must perform unit tests, otherwise it executes integration tests actions.
	 * @throws Exception	<i>to do</i>.
	 */
	protected			BoxUnitTester(boolean isUnitTest) throws Exception
	{
		this(isUnitTest,
			 Box.USER_INBOUND_PORT_URI,
			 Box.EXTERNAL_CONTROL_INBOUND_PORT_URI);
	}

	/**
	 * create a Box test component.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code BoxUserInboundPortURI != null && !BoxUserInboundPortURI.isEmpty()}
	 * pre	{@code BoxExternalControlInboundPortURI != null && !BoxExternalControlInboundPortURI.isEmpty()}
	 * post	{@code true}	// no postcondition.
	 * </pre>
	 *
	 * @param isUnitTest							true if the component must perform unit tests, otherwise it executes integration tests actions.
	 * @param BoxUserInboundPortURI				URI of the user component interface inbound port.
	 * @param BoxExternalControlInboundPortURI	URI of the external control component interface inbound port.
	 * @throws Exception							<i>to do</i>.
	 */
	protected			BoxUnitTester(
		boolean isUnitTest,
		String BoxUserInboundPortURI,
		String BoxExternalControlInboundPortURI
		) throws Exception
	{
		super(1, 1);
		this.isUnitTest = isUnitTest;
		this.initialise(BoxUserInboundPortURI,
						BoxExternalControlInboundPortURI);
	}

	/**
	 * create a Box test component.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code BoxUserInboundPortURI != null && !BoxUserInboundPortURI.isEmpty()}
	 * pre	{@code BoxExternalControlInboundPortURI != null && !BoxExternalControlInboundPortURI.isEmpty()}
	 * post	{@code true}	// no postcondition.
	 * </pre>
	 *
	 * @param isUnitTest							true if the component must perform unit tests, otherwise it executes integration tests actions.
	 * @param reflectionInboundPortURI				URI of the reflection inbound port of the component.
	 * @param BoxUserInboundPortURI				URI of the user component interface inbound port.
	 * @param BoxExternalControlInboundPortURI	URI of the external control component interface inbound port.
	 * @throws Exception							<i>to do</i>.
	 */
	protected			BoxUnitTester(
		boolean isUnitTest,
		String reflectionInboundPortURI,
		String BoxUserInboundPortURI,
		String BoxExternalControlInboundPortURI
		) throws Exception
	{
		super(reflectionInboundPortURI, 1, 1);
		this.isUnitTest = isUnitTest;
		this.initialise(BoxUserInboundPortURI,
						BoxExternalControlInboundPortURI);
	}

	/**
	 * initialise a Box test component.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code BoxUserInboundPortURI != null && !BoxUserInboundPortURI.isEmpty()}
	 * pre	{@code BoxExternalControlInboundPortURI != null && !BoxExternalControlInboundPortURI.isEmpty()}
	 * post	{@code true}	// no postcondition.
	 * </pre>
	 *
	 * @param BoxUserInboundPortURI				URI of the user component interface inbound port.
	 * @param BoxExternalControlInboundPortURI	URI of the external control component interface inbound port.
	 * @throws Exception							<i>to do</i>.
	 */
	protected void		initialise(
		String BoxUserInboundPortURI,
		String BoxExternalControlInboundPortURI
		) throws Exception
	{
		this.BoxUserInboundPortURI = BoxUserInboundPortURI;
		this.hop = new BoxUserOutboundPort(this);
		this.hop.publishPort();
		this.BoxExternalControlInboundPortURI =
									BoxExternalControlInboundPortURI;
		this.hecop = new BoxExternalControlOutboundPort(this);
		this.hecop.publishPort();
		this.haop = new AdjustableOutboundPort(this);
		this.haop.publishPort();

		if (VERBOSE) {
			this.tracer.get().setTitle("Box tester component");
			this.tracer.get().setRelativePosition(X_RELATIVE_POSITION,
												  Y_RELATIVE_POSITION);
			this.toggleTracing();
		}

		this.statistics = new TestsStatistics();

		assert	BoxUnitTester.implementationInvariants(this) :
				new ImplementationInvariantException(
						"BoxTester.implementationInvariants(this)");
		assert	BoxUnitTester.invariants(this) :
				new InvariantException("BoxTester.invariants(this)");
	}

	// -------------------------------------------------------------------------
	// Component services implementation
	// -------------------------------------------------------------------------

	/**
	 * test getting the state of the Box.
	 * 
	 * <p><strong>Description</strong></p>
	 * 
	 * <p>Gherkin specification</p>
	 * <p></p>
	 * <pre>
	 * Feature: getting the state of the Box
	 *   Scenario: getting the state of the Box when off
	 *     Given the Box is initialised
	 *     And the Box has not been used yet
	 *     When I test the state of the Box
	 *     Then the state of the Box is off
	 * </pre>
	 * 
	 * <p><strong>Contract</strong></p>
	 * 
	 * <pre>
	 * pre	{@code true}	// no precondition.
	 * post	{@code true}	// no postcondition.
	 * </pre>
	 *
	 */
	protected void		testOff()
	{
		this.logMessage("Feature: getting the state of the Box");
		this.logMessage("  Scenario: getting the state of the Box when off");
		this.logMessage("    Given the Box is initialised");
		this.logMessage("    And the Box has not been used yet");
		try {
			this.logMessage("    When I test the state of the Box");
			boolean result = !this.hop.on();
			if (result) {
				this.logMessage("    Then the state of the Box is off");
			} else {
				this.logMessage("     but was: on");
				this.statistics.incorrectResult();
			}
		} catch (Throwable e) {
			this.statistics.incorrectResult();
			this.logMessage("     but the exception " + e + " has been raised");
		}

		this.statistics.updateStatistics();
	}

	/**
	 * test switching on and off the Box.
	 * 
	 * <p><strong>Description</strong></p>
	 * 
	 * <p>Gherkin specification</p>
	 * <p></p>
	 * <pre>
	 * Feature: switching on and off the Box
	 *   Scenario: switching on the Box when off
	 *     Given the Box is initialised
	 *     And the Box has not been used yet
	 *     When I switch on the Box
	 *     Then the state of the Box is on
	 *   Scenario: switching off the Box when on
	 *     Given the Box is initialised
	 *     And the Box is on
	 *     When I switch off the Box
	 *     Then the state of the Box is off
	 * </pre>
	 * 
	 * <p><strong>Contract</strong></p>
	 * 
	 * <pre>
	 * pre	{@code true}	// no precondition.
	 * post	{@code true}	// no postcondition.
	 * </pre>
	 *
	 */
	protected void		testSwitchOnSwitchOff()
	{
		this.logMessage("Feature: switching on and off the Box");

		this.logMessage("  Scenario: switching on the Box when off");
		this.logMessage("    Given the Box is initialised");
		this.logMessage("    And the Box has not been used yet");
		boolean result;
		try {
			this.logMessage("    When I switch on the Box");
			this.hop.switchOn();
			result = this.hop.on();
			if (result) {
				this.logMessage("    Then the state of the Box is on");
			} else {
				this.logMessage("     but was: off");
				this.statistics.incorrectResult();
			}
		} catch (Throwable e) {
			this.statistics.incorrectResult();
			this.logMessage("     but the exception " + e + " has been raised");
		}

		this.statistics.updateStatistics();

		this.logMessage("  Scenario: switching off the Box when on");
		this.logMessage("    Given the Box is initialised");
		this.logMessage("    And the Box is on");
		try {
			this.logMessage("    When I switch off the Box");
			this.hop.switchOff();
			result = !this.hop.on();
			if (result) {
				this.logMessage("    Then the state of the Box is off");
			} else {
				this.logMessage("     but was: on");
				this.statistics.incorrectResult();
			}
		} catch (Throwable e) {
			this.statistics.incorrectResult();
			this.logMessage("     but the exception " + e + " has been raised");
		}

		this.statistics.updateStatistics();
	}

	/**
	 * check that the Box is in the mode {@code expectedMode} and that its
	 * current power level is the power of this mode, when asked through
	 * {@code port}; log the steps and record an incorrect
	 * result in the statistics if a check fails.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code port != null}
	 * pre	{@code expectedMode >= Box.MIN_MODE && expectedMode <= Box.MAX_MODE}
	 * post	{@code true}	// no postcondition.
	 * </pre>
	 *
	 * @param port			port used to ask the Box.
	 * @param expectedMode	the mode the Box must be in.
	 * @param stepMessage	text of the first step, starting with "Then" or "And".
	 * @throws Exception	<i>to do</i>.
	 */
	protected void		checkModeAndPower(
		BoxExternalControlCI port,
		int expectedMode,
		String stepMessage
		) throws Exception
	{
		assert	port != null : new PreconditionException("port != null");
		assert	expectedMode >= Box.MIN_MODE && expectedMode <= Box.MAX_MODE :
				new PreconditionException(
						"expectedMode >= Box.MIN_MODE && "
						+ "expectedMode <= Box.MAX_MODE");

		int mode = port.getMode();
		if (mode == expectedMode) {
			this.logMessage("    " + stepMessage);
		} else {
			this.logMessage("     but the mode was: " + mode);
			this.statistics.incorrectResult();
		}

		double expectedPower =
				BoxConfigurationI.modePower(expectedMode).getData();
		TimedMeasure<Double> power = port.getCurrentPowerLevel();
		if (power.getMeasure().getData() == expectedPower &&
				power.getMeasure().getMeasurementUnit().equals(Box.POWER_UNIT)) {
			this.logMessage("    And the current power level is the power of"
							+ " mode " + expectedMode + " (" + expectedPower
							+ " W)");
		} else {
			this.logMessage("     but the current power level was: " +
							power.getMeasure());
			this.statistics.incorrectResult();
		}
	}

	/**
	 * test getting the maximum power level of the Box.
	 *
	 * <p><strong>Description</strong></p>
	 *
	 * <p>Gherkin specification</p>
	 * <p></p>
	 * <pre>
	 * Feature: getting the maximum power level of the Box
	 *   Scenario: getting the maximum power level through the user interface
	 *     Given the Box is on
	 *     When I get the maximum power level through the user interface
	 *     Then the result is the power of the largest mode (15 W)
	 *   Scenario: getting the maximum power level through the external control interface
	 *     Given the Box is on
	 *     When I get the maximum power level through the external control interface
	 *     Then the result is the power of the largest mode (15 W)
	 * </pre>
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code true}	// no precondition.
	 * post	{@code true}	// no postcondition.
	 * </pre>
	 *
	 */
	protected void		testMaxPowerLevel()
	{
		this.logMessage("Feature: getting the maximum power level of the Box");
		this.scenarioMaxPowerLevel(this.hop, "user");
		this.scenarioMaxPowerLevel(this.hecop, "external control");
	}

	/**
	 * run the scenario "getting the maximum power level" through
	 * {@code port}.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code port != null}
	 * post	{@code true}	// no postcondition.
	 * </pre>
	 *
	 * @param port			port used to ask the Box.
	 * @param interfaceName	name of the interface used, for the messages.
	 */
	protected void		scenarioMaxPowerLevel(
		BoxExternalControlCI port,
		String interfaceName
		)
	{
		assert	port != null : new PreconditionException("port != null");

		this.logMessage("  Scenario: getting the maximum power level through"
						+ " the " + interfaceName + " interface");
		this.logMessage("    Given the Box is on");
		try {
			this.hop.switchOn();
			this.logMessage("    When I get the maximum power level through the "
							+ interfaceName + " interface");
			Measure<Double> powerLevel = port.getMaxPowerLevel();
			if (powerLevel.getData().doubleValue() ==
							Box.MODE_3_POWER.getData().doubleValue() &&
					powerLevel.getMeasurementUnit().equals(Box.POWER_UNIT)) {
				this.logMessage("    Then the result is the power of the largest"
								+ " mode (" + Box.MODE_3_POWER.getData()
								+ " W)");
			} else {
				this.statistics.incorrectResult();
				this.logMessage("     but was: " + powerLevel);
			}
		} catch (Throwable e) {
			this.statistics.incorrectResult();
			this.logMessage("     but the exception " + e + " has been raised");
		} finally {
			this.switchOffIfOn();
		}

		this.statistics.updateStatistics();
	}

	/**
	 * test getting and setting the mode of the Box through the user and the
	 * external control interfaces.
	 *
	 * <p><strong>Description</strong></p>
	 *
	 * <p>Gherkin specification</p>
	 * <p></p>
	 * <pre>
	 * Feature: getting and setting the mode of the Box
	 *   Scenario: getting the mode through the user interface just after switching on
	 *     Given the Box is initialised
	 *     And the Box is off
	 *     When I switch on the Box
	 *     And I get the mode through the user interface
	 *     Then the mode is the default mode (2 = WIFI)
	 *     And the current power level is the power of mode 2
	 *   Scenario: getting the mode through the external control interface just after switching on
	 *     Given the Box has just been switched on
	 *     When I get the mode through the external control interface
	 *     Then the mode is the default mode (2 = WIFI)
	 *     And the current power level is the power of mode 2
	 *   Scenario: setting the mode to M through the user interface (for M = 1, 2, 3)
	 *     Given the Box is on
	 *     When I set the mode to M through the user interface
	 *     Then the mode is M
	 *     And the current power level is the power of mode M
	 *   Scenario: setting the mode to M through the external control interface (for M = 1, 2, 3)
	 *     Given the Box is on
	 *     When I set the mode to M through the external control interface
	 *     Then the mode is M
	 *     And the current power level is the power of mode M
	 *   Scenario: switching the Box off and on again puts it back in the default mode
	 *     Given the Box is on
	 *     And the Box is in mode 3
	 *     When I switch off the Box
	 *     And I switch on the Box
	 *     Then the mode is the default mode (2 = WIFI)
	 *     And the current power level is the power of mode 2
	 * </pre>
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code true}	// no precondition.
	 * post	{@code true}	// no postcondition.
	 * </pre>
	 *
	 */
	protected void		testMode()
	{
		this.logMessage("Feature: getting and setting the mode of the Box");

		this.logMessage("  Scenario: getting the mode through the user interface"
						+ " just after switching on");
		this.logMessage("    Given the Box is initialised");
		this.logMessage("    And the Box is off");
		try {
			if (this.hop.on()) {
				this.logMessage("     but was: on");
				this.statistics.failedCondition();
			}
			this.logMessage("    When I switch on the Box");
			this.hop.switchOn();
			this.logMessage("    And I get the mode through the user interface");
			this.checkModeAndPower(this.hop, Box.DEFAULT_MODE,
								   "Then the mode is the default mode ("
								   + Box.DEFAULT_MODE + " = WIFI)");
		} catch (Throwable e) {
			this.statistics.incorrectResult();
			this.logMessage("     but the exception " + e + " has been raised");
		}

		this.statistics.updateStatistics();

		this.logMessage("  Scenario: getting the mode through the external"
						+ " control interface just after switching on");
		this.logMessage("    Given the Box has just been switched on");
		try {
			this.logMessage("    When I get the mode through the external control"
							+ " interface");
			this.checkModeAndPower(this.hecop, Box.DEFAULT_MODE,
								   "Then the mode is the default mode ("
								   + Box.DEFAULT_MODE + " = WIFI)");
		} catch (Throwable e) {
			this.statistics.incorrectResult();
			this.logMessage("     but the exception " + e + " has been raised");
		}

		this.statistics.updateStatistics();

		for (int m = Box.MIN_MODE ; m <= Box.MAX_MODE ; m++) {
			this.scenarioSetMode(this.hop, "user", m);
		}
		for (int m = Box.MIN_MODE ; m <= Box.MAX_MODE ; m++) {
			this.scenarioSetMode(this.hecop, "external control", m);
		}

		this.logMessage("  Scenario: switching the Box off and on again puts it"
						+ " back in the default mode");
		this.logMessage("    Given the Box is on");
		this.logMessage("    And the Box is in mode " + Box.MAX_MODE);
		try {
			if (!this.hop.on()) {
				this.logMessage("     but was: off");
				this.statistics.failedCondition();
			}
			this.hop.setMode(Box.MAX_MODE);
			this.logMessage("    When I switch off the Box");
			this.hop.switchOff();
			this.logMessage("    And I switch on the Box");
			this.hop.switchOn();
			this.checkModeAndPower(this.hop, Box.DEFAULT_MODE,
								   "Then the mode is the default mode ("
								   + Box.DEFAULT_MODE + " = WIFI)");
		} catch (Throwable e) {
			this.statistics.incorrectResult();
			this.logMessage("     but the exception " + e + " has been raised");
		} finally {
			this.switchOffIfOn();
		}

		this.statistics.updateStatistics();
	}

	/**
	 * run the scenario "setting the mode to {@code mode}" through
	 * {@code port}; the Box must be on.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code port != null}
	 * pre	{@code mode >= Box.MIN_MODE && mode <= Box.MAX_MODE}
	 * post	{@code true}	// no postcondition.
	 * </pre>
	 *
	 * @param port			port used to set and check the mode.
	 * @param interfaceName	name of the interface used, for the messages.
	 * @param mode			the mode to set.
	 */
	protected void		scenarioSetMode(
		BoxExternalControlCI port,
		String interfaceName,
		int mode
		)
	{
		assert	port != null : new PreconditionException("port != null");
		assert	mode >= Box.MIN_MODE && mode <= Box.MAX_MODE :
				new PreconditionException(
						"mode >= Box.MIN_MODE && mode <= Box.MAX_MODE");

		this.logMessage("  Scenario: setting the mode to " + mode + " through"
						+ " the " + interfaceName + " interface");
		this.logMessage("    Given the Box is on");
		try {
			if (!port.on()) {
				this.logMessage("     but was: off");
				this.statistics.failedCondition();
			}
			this.logMessage("    When I set the mode to " + mode + " through the "
							+ interfaceName + " interface");
			port.setMode(mode);
			this.checkModeAndPower(port, mode, "Then the mode is " + mode);
		} catch (Throwable e) {
			this.statistics.incorrectResult();
			this.logMessage("     but the exception " + e + " has been raised");
		}

		this.statistics.updateStatistics();
	}

	/**
	 * test the adjustment of the Box by the household energy manager through
	 * the generic interface {@code AdjustableCI} and the connector
	 * {@code BoxConnector}.
	 *
	 * <p><strong>Description</strong></p>
	 *
	 * <p>Gherkin specification</p>
	 * <p></p>
	 * <pre>
	 * Feature: adjusting the Box through the AdjustableCI interface
	 *   Scenario: getting the maximum mode
	 *     Given the Box is on
	 *     When I get the maximum mode through the adjustable interface
	 *     Then the maximum mode is 3
	 *   Scenario: getting the current mode just after switching on
	 *     Given the Box has just been switched on
	 *     When I get the current mode through the adjustable interface
	 *     Then the current mode is the default mode (2 = WIFI)
	 *   Scenario: setting the mode through the adjustable interface
	 *     Given the Box is on
	 *     And the Box is not suspended
	 *     When I set the mode to 1 through the adjustable interface
	 *     Then the operation succeeds
	 *     And the current mode is 1
	 *     And the Box is in mode 1 with the power of mode 1
	 *   Scenario: going up one mode
	 *     Given the Box is on and in mode 1
	 *     When I go up one mode through the adjustable interface
	 *     Then the operation succeeds
	 *     And the current mode is 2
	 *     And the Box is in mode 2 with the power of mode 2
	 *   Scenario: going down one mode
	 *     Given the Box is on and in mode 3
	 *     When I go down one mode through the adjustable interface
	 *     Then the operation succeeds
	 *     And the current mode is 2
	 *     And the Box is in mode 2 with the power of mode 2
	 *   Scenario: getting the consumption of each mode
	 *     Given the Box is on
	 *     When I get the consumption of each mode through the adjustable interface
	 *     Then the consumption of each mode M is the power of mode M
	 *   Scenario: suspending the Box
	 *     Given the Box is on and in mode 3
	 *     And the Box is not suspended
	 *     When I suspend the Box through the adjustable interface
	 *     Then the operation succeeds
	 *     And the Box is suspended
	 *     And the Box is in mode 1 (STANDBY) with the power of mode 1
	 *     And the emergency is 0.0
	 *   Scenario: resuming the Box
	 *     Given the Box is suspended
	 *     And the Box was in mode 3 before the suspension
	 *     When I resume the Box through the adjustable interface
	 *     Then the operation succeeds
	 *     And the Box is not suspended
	 *     And the current mode is 3 again
	 *     And the Box is in mode 3 with the power of mode 3
	 * </pre>
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code true}	// no precondition.
	 * post	{@code true}	// no postcondition.
	 * </pre>
	 *
	 */
	protected void		testAdjustable()
	{
		this.logMessage("Feature: adjusting the Box through the AdjustableCI"
						+ " interface");

		this.logMessage("  Scenario: getting the maximum mode");
		this.logMessage("    Given the Box is on");
		try {
			this.hop.switchOn();
			this.logMessage("    When I get the maximum mode through the"
							+ " adjustable interface");
			int maxMode = this.haop.maxMode();
			if (maxMode == Box.MAX_MODE) {
				this.logMessage("    Then the maximum mode is " + Box.MAX_MODE);
			} else {
				this.logMessage("     but was: " + maxMode);
				this.statistics.incorrectResult();
			}
		} catch (Throwable e) {
			this.statistics.incorrectResult();
			this.logMessage("     but the exception " + e + " has been raised");
		}

		this.statistics.updateStatistics();

		this.logMessage("  Scenario: getting the current mode just after"
						+ " switching on");
		this.logMessage("    Given the Box has just been switched on");
		try {
			this.logMessage("    When I get the current mode through the"
							+ " adjustable interface");
			int mode = this.haop.currentMode();
			if (mode == Box.DEFAULT_MODE) {
				this.logMessage("    Then the current mode is the default mode ("
								+ Box.DEFAULT_MODE + " = WIFI)");
			} else {
				this.logMessage("     but was: " + mode);
				this.statistics.incorrectResult();
			}
		} catch (Throwable e) {
			this.statistics.incorrectResult();
			this.logMessage("     but the exception " + e + " has been raised");
		}

		this.statistics.updateStatistics();

		this.logMessage("  Scenario: setting the mode through the adjustable"
						+ " interface");
		this.logMessage("    Given the Box is on");
		this.logMessage("    And the Box is not suspended");
		try {
			if (this.haop.suspended()) {
				this.logMessage("     but was: suspended");
				this.statistics.failedCondition();
			}
			this.logMessage("    When I set the mode to 1 through the adjustable"
							+ " interface");
			this.checkAdjustableResult(this.haop.setMode(1), 1);
		} catch (Throwable e) {
			this.statistics.incorrectResult();
			this.logMessage("     but the exception " + e + " has been raised");
		}

		this.statistics.updateStatistics();

		this.logMessage("  Scenario: going up one mode");
		this.logMessage("    Given the Box is on and in mode 1");
		try {
			if (this.hop.getMode() != 1) {
				this.logMessage("     but was in mode: " + this.hop.getMode());
				this.statistics.failedCondition();
			}
			this.logMessage("    When I go up one mode through the adjustable"
							+ " interface");
			this.checkAdjustableResult(this.haop.upMode(), 2);
		} catch (Throwable e) {
			this.statistics.incorrectResult();
			this.logMessage("     but the exception " + e + " has been raised");
		}

		this.statistics.updateStatistics();

		this.logMessage("  Scenario: going down one mode");
		this.logMessage("    Given the Box is on and in mode 3");
		try {
			this.haop.setMode(3);
			if (this.hop.getMode() != 3) {
				this.logMessage("     but was in mode: " + this.hop.getMode());
				this.statistics.failedCondition();
			}
			this.logMessage("    When I go down one mode through the adjustable"
							+ " interface");
			this.checkAdjustableResult(this.haop.downMode(), 2);
		} catch (Throwable e) {
			this.statistics.incorrectResult();
			this.logMessage("     but the exception " + e + " has been raised");
		}

		this.statistics.updateStatistics();

		this.logMessage("  Scenario: getting the consumption of each mode");
		this.logMessage("    Given the Box is on");
		try {
			this.logMessage("    When I get the consumption of each mode through"
							+ " the adjustable interface");
			boolean allCorrect = true;
			for (int m = 1 ; m <= this.haop.maxMode() ; m++) {
				double consumption = this.haop.getModeConsumption(m);
				double expected = BoxConfigurationI.modePower(m).getData();
				if (consumption != expected) {
					allCorrect = false;
					this.logMessage("     but the consumption of mode " + m +
									" was: " + consumption);
				}
			}
			if (allCorrect) {
				this.logMessage("    Then the consumption of each mode M is the"
								+ " power of mode M ("
								+ Box.MODE_1_POWER.getData() + " W, "
								+ Box.MODE_2_POWER.getData() + " W, "
								+ Box.MODE_3_POWER.getData() + " W)");
			} else {
				this.statistics.incorrectResult();
			}
		} catch (Throwable e) {
			this.statistics.incorrectResult();
			this.logMessage("     but the exception " + e + " has been raised");
		}

		this.statistics.updateStatistics();

		this.logMessage("  Scenario: suspending the Box");
		this.logMessage("    Given the Box is on and in mode 3");
		this.logMessage("    And the Box is not suspended");
		try {
			this.haop.setMode(3);
			if (this.hop.getMode() != 3 || this.haop.suspended()) {
				this.logMessage("     but was in mode " + this.hop.getMode() +
								" and suspended = " + this.haop.suspended());
				this.statistics.failedCondition();
			}
			this.logMessage("    When I suspend the Box through the adjustable"
							+ " interface");
			boolean result = this.haop.suspend();
			if (result) {
				this.logMessage("    Then the operation succeeds");
			} else {
				this.logMessage("     but the operation failed");
				this.statistics.incorrectResult();
			}
			if (this.haop.suspended()) {
				this.logMessage("    And the Box is suspended");
			} else {
				this.logMessage("     but the Box is not suspended");
				this.statistics.incorrectResult();
			}
			this.checkModeAndPower(this.hop, Box.MIN_MODE,
								   "And the Box is in mode " + Box.MIN_MODE
								   + " (STANDBY)");
			double emergency = this.haop.emergency();
			if (emergency == 0.0) {
				this.logMessage("    And the emergency is 0.0");
			} else {
				this.logMessage("     but the emergency was: " + emergency);
				this.statistics.incorrectResult();
			}
		} catch (Throwable e) {
			this.statistics.incorrectResult();
			this.logMessage("     but the exception " + e + " has been raised");
		}

		this.statistics.updateStatistics();

		this.logMessage("  Scenario: resuming the Box");
		this.logMessage("    Given the Box is suspended");
		this.logMessage("    And the Box was in mode 3 before the suspension");
		try {
			if (!this.haop.suspended()) {
				this.logMessage("     but was: not suspended");
				this.statistics.failedCondition();
			}
			this.logMessage("    When I resume the Box through the adjustable"
							+ " interface");
			boolean result = this.haop.resume();
			if (result) {
				this.logMessage("    Then the operation succeeds");
			} else {
				this.logMessage("     but the operation failed");
				this.statistics.incorrectResult();
			}
			if (!this.haop.suspended()) {
				this.logMessage("    And the Box is not suspended");
			} else {
				this.logMessage("     but the Box is still suspended");
				this.statistics.incorrectResult();
			}
			int mode = this.haop.currentMode();
			if (mode == 3) {
				this.logMessage("    And the current mode is 3 again");
			} else {
				this.logMessage("     but the current mode was: " + mode);
				this.statistics.incorrectResult();
			}
			this.checkModeAndPower(this.hop, 3, "And the Box is in mode 3");
		} catch (Throwable e) {
			this.statistics.incorrectResult();
			this.logMessage("     but the exception " + e + " has been raised");
		} finally {
			this.switchOffIfOn();
		}

		this.statistics.updateStatistics();
	}

	/**
	 * check the result of a mode change made through the adjustable
	 * interface: the operation must succeed, the adjustable interface must
	 * give {@code expectedMode} as current mode, and the Box must be in
	 * {@code expectedMode} with the power of this mode.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code expectedMode >= Box.MIN_MODE && expectedMode <= Box.MAX_MODE}
	 * post	{@code true}	// no postcondition.
	 * </pre>
	 *
	 * @param result		the result returned by the operation.
	 * @param expectedMode	the mode the Box must be in.
	 * @throws Exception	<i>to do</i>.
	 */
	protected void		checkAdjustableResult(boolean result, int expectedMode)
	throws Exception
	{
		assert	expectedMode >= Box.MIN_MODE && expectedMode <= Box.MAX_MODE :
				new PreconditionException(
						"expectedMode >= Box.MIN_MODE && "
						+ "expectedMode <= Box.MAX_MODE");

		if (result) {
			this.logMessage("    Then the operation succeeds");
		} else {
			this.logMessage("     but the operation failed");
			this.statistics.incorrectResult();
		}
		int mode = this.haop.currentMode();
		if (mode == expectedMode) {
			this.logMessage("    And the current mode is " + expectedMode);
		} else {
			this.logMessage("     but the current mode was: " + mode);
			this.statistics.incorrectResult();
		}
		this.checkModeAndPower(this.hop, expectedMode,
							   "And the Box is in mode " + expectedMode);
	}

	/**
	 * switch off the Box if it is on; used to clean up after a scenario.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code true}	// no precondition.
	 * post	{@code true}	// no postcondition.
	 * </pre>
	 *
	 */
	protected void		switchOffIfOn()
	{
		try {
			if (this.hop.on()) {
				this.hop.switchOff();
			}
		} catch (Throwable e) {
			this.logMessage("unexpected exception " + e +
							" raised by a switchOff()");
		}
	}

	/**
	 * run all unit tests.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code true}	// no precondition.
	 * post	{@code true}	// no postcondition.
	 * </pre>
	 *
	 */
	protected void		runAllUnitTests()
	{
		this.testOff();
		this.testSwitchOnSwitchOff();
		this.testMaxPowerLevel();
		this.testMode();
		this.testAdjustable();

		this.statistics.statisticsReport(this);
	}

	// -------------------------------------------------------------------------
	// Component life-cycle
	// -------------------------------------------------------------------------

	/**
	 * @see fr.sorbonne_u.components.AbstractComponent#start()
	 */
	@Override
	public synchronized void	start() throws ComponentStartException
	{
		super.start();

		try {
			this.doPortConnection(
					this.hop.getPortURI(),
					this.BoxUserInboundPortURI,
					BoxUserConnector.class.getCanonicalName());
			this.doPortConnection(
					this.hecop.getPortURI(),
					BoxExternalControlInboundPortURI,
					BoxExternalControlConnector.class.getCanonicalName());
			this.doPortConnection(
					this.haop.getPortURI(),
					BoxExternalControlInboundPortURI,
					BoxConnector.class.getCanonicalName());
		} catch (Throwable e) {
			throw new ComponentStartException(e) ;
		}
	}

	/**
	 * @see fr.sorbonne_u.components.AbstractComponent#execute()
	 */
	@Override
	public synchronized void	execute() throws Exception
	{
		if (this.isUnitTest) {
			this.runAllUnitTests();
		} else {
			ClocksServerOutboundPort clocksServerOutboundPort =
											new ClocksServerOutboundPort(this);
			clocksServerOutboundPort.publishPort();
			this.doPortConnection(
					clocksServerOutboundPort.getPortURI(),
					ClocksServer.STANDARD_INBOUNDPORT_URI,
					ClocksServerConnector.class.getCanonicalName());
			this.traceMessage("Box tester gets the clock.\n");
			AcceleratedClock ac =
					clocksServerOutboundPort.getClock(
										CVMIntegrationTest.CLOCK_URI);
			this.doPortDisconnection(
						clocksServerOutboundPort.getPortURI());
			clocksServerOutboundPort.unpublishPort();
			clocksServerOutboundPort = null;

			Instant startInstant = ac.getStartInstant();
			Instant BoxSwitchOn = startInstant.plusSeconds(SWITCH_ON_DELAY);
			Instant BoxSwitchOff = startInstant.plusSeconds(SWITCH_OFF_DELAY);
			this.traceMessage("Box tester waits until start.\n");
			ac.waitUntilStart();
			this.traceMessage("Box tester schedules switch on and off.\n");
			long delayToSwitchOn = ac.nanoDelayUntilInstant(BoxSwitchOn);
			long delayToSwitchOff = ac.nanoDelayUntilInstant(BoxSwitchOff);

			// This is to avoid mixing the 'this' of the task object with the 'this'
			// representing the component object in the code of the next methods run
			AbstractComponent o = this;

			// schedule the switch on Box
			this.scheduleTaskOnComponent(
					new AbstractComponent.AbstractTask() {
						@Override
						public void run() {
							try {
								o.traceMessage("Box switches on.\n");
								hop.switchOn();
							} catch (Throwable e) {
								e.printStackTrace();
							}
						}
					}, delayToSwitchOn, TimeUnit.NANOSECONDS);

			// to be completed with a more covering scenario

			// schedule the switch off Box
			this.scheduleTaskOnComponent(
					new AbstractComponent.AbstractTask() {
						@Override
						public void run() {
							try {
								o.traceMessage("Box switches off.\n");
								hop.switchOff();
							} catch (Throwable e) {
								e.printStackTrace();
							}
						}
					}, delayToSwitchOff, TimeUnit.NANOSECONDS);
		}
	}

	/**
	 * @see fr.sorbonne_u.components.AbstractComponent#finalise()
	 */
	@Override
	public synchronized void	finalise() throws Exception
	{
		this.doPortDisconnection(this.hop.getPortURI());
		this.doPortDisconnection(this.hecop.getPortURI());
		this.doPortDisconnection(this.haop.getPortURI());
		super.finalise();
	}

	/**
	 * @see fr.sorbonne_u.components.AbstractComponent#shutdown()
	 */
	@Override
	public synchronized void	shutdown() throws ComponentShutdownException
	{
		try {
			this.hop.unpublishPort();
			this.hecop.unpublishPort();
			this.haop.unpublishPort();
		} catch (Throwable e) {
			throw new ComponentShutdownException(e) ;
		}
		super.shutdown();
	}
}
// -----------------------------------------------------------------------------
