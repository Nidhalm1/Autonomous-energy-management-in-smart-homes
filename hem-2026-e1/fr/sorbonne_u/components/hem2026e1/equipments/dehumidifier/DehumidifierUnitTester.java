package fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier;

import java.time.Instant;
import java.util.concurrent.TimeUnit;
import fr.sorbonne_u.alasca.physical_data.Measure;
import fr.sorbonne_u.components.AbstractComponent;
import fr.sorbonne_u.components.annotations.RequiredInterfaces;
import fr.sorbonne_u.components.exceptions.ComponentShutdownException;
import fr.sorbonne_u.components.exceptions.ComponentStartException;
import fr.sorbonne_u.components.hem2026.bases.AdjustableCI;
import fr.sorbonne_u.components.hem2026e1.CVMIntegrationTest;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.connections.DehumidifierExternalControlConnector;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.connections.DehumidifierExternalControlOutboundPort;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.connections.DehumidifierInternalControlConnector;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.connections.DehumidifierInternalControlOutboundPort;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.connections.DehumidifierUserConnector;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.connections.DehumidifierUserOutboundPort;
import fr.sorbonne_u.components.hem2026e1.equipments.hem.AdjustableOutboundPort;
import fr.sorbonne_u.components.hem2026e1.equipments.hem.DehumidifierConnector;
import fr.sorbonne_u.components.utils.tests.TestsStatistics;
import fr.sorbonne_u.utils.aclocks.AcceleratedClock;
import fr.sorbonne_u.utils.aclocks.ClocksServer;
import fr.sorbonne_u.utils.aclocks.ClocksServerCI;
import fr.sorbonne_u.utils.aclocks.ClocksServerConnector;
import fr.sorbonne_u.utils.aclocks.ClocksServerOutboundPort;

@RequiredInterfaces(required = {
	DehumidifierUserCI.class,
	DehumidifierInternalControlCI.class,
	AdjustableCI.class,
	ClocksServerCI.class
})
public class DehumidifierUnitTester
extends		AbstractComponent
{
	public static final int	SWITCH_ON_DELAY = 2;
	public static final int	SWITCH_OFF_DELAY = 9;

	public static boolean	VERBOSE = false;
	public static int		X_RELATIVE_POSITION = 0;
	public static int		Y_RELATIVE_POSITION = 0;

	protected final boolean	isUnitTest;
	protected String		userInboundPortURI;
	protected String		internalControlInboundPortURI;
	protected String		externalControlInboundPortURI;

	protected DehumidifierUserOutboundPort				dop;
	protected DehumidifierInternalControlOutboundPort	dicop;
	protected DehumidifierExternalControlOutboundPort	decop;
	protected AdjustableOutboundPort					daop;
	protected TestsStatistics							statistics;

	protected DehumidifierUnitTester(boolean isUnitTest) throws Exception
	{
		this(isUnitTest,
			 Dehumidifier.USER_INBOUND_PORT_URI,
			 Dehumidifier.INTERNAL_CONTROL_INBOUND_PORT_URI,
			 Dehumidifier.EXTERNAL_CONTROL_INBOUND_PORT_URI);
	}

	protected DehumidifierUnitTester(
		boolean isUnitTest,
		String userInboundPortURI,
		String internalControlInboundPortURI,
		String externalControlInboundPortURI
		) throws Exception
	{
		super(1, 1);
		this.isUnitTest = isUnitTest;
		this.userInboundPortURI = userInboundPortURI;
		this.internalControlInboundPortURI = internalControlInboundPortURI;
		this.externalControlInboundPortURI = externalControlInboundPortURI;

		this.dop = new DehumidifierUserOutboundPort(this);
		this.dop.publishPort();
		this.dicop = new DehumidifierInternalControlOutboundPort(this);
		this.dicop.publishPort();
		this.decop = new DehumidifierExternalControlOutboundPort(this);
		this.decop.publishPort();
		this.daop = new AdjustableOutboundPort(this);
		this.daop.publishPort();

		if (VERBOSE) {
			this.tracer.get().setTitle("Dehumidifier tester component");
			this.tracer.get().setRelativePosition(X_RELATIVE_POSITION, Y_RELATIVE_POSITION);
			this.toggleTracing();
		}
		this.statistics = new TestsStatistics();
	}

	@Override
	public synchronized void start() throws ComponentStartException
	{
		super.start();
		try {
			this.doPortConnection(
					this.dop.getPortURI(),
					this.userInboundPortURI,
					DehumidifierUserConnector.class.getCanonicalName());
			this.doPortConnection(
					this.dicop.getPortURI(),
					this.internalControlInboundPortURI,
					DehumidifierInternalControlConnector.class.getCanonicalName());
			this.doPortConnection(
					this.decop.getPortURI(),
					this.externalControlInboundPortURI,
					DehumidifierExternalControlConnector.class.getCanonicalName());
			this.doPortConnection(
					this.daop.getPortURI(),
					this.externalControlInboundPortURI,
					DehumidifierConnector.class.getCanonicalName());
		} catch (Throwable e) {
			throw new ComponentStartException(e);
		}
	}

	protected void runAllUnitTests() throws Exception
	{
		// 1. Switch on / off & target humidity
		assert !this.dop.on();
		this.dop.switchOn();
		assert this.dop.on();
		this.dop.setTargetHumidity(new Measure<>(45.0, Dehumidifier.HUMIDITY_UNIT));
		assert this.dop.getTargetHumidity().getData() == 45.0;
		assert this.dop.getCurrentHumidity().getData() ==
				Dehumidifier.FAKE_CURRENT_HUMIDITY.getData();
		this.statistics.updateStatistics();

		// 2. Internal control (start / stop dehumidifying)
		assert !this.dicop.dehumidifying();
		this.dicop.startDehumidifying();
		assert this.dicop.dehumidifying();
		this.dicop.stopDehumidifying();
		assert !this.dicop.dehumidifying();
		this.statistics.updateStatistics();

		// 3. External control (power level)
		assert this.decop.getMaxPowerLevel().getData() ==
				Dehumidifier.MAX_POWER_LEVEL.getData();
		this.decop.setCurrentPowerLevel(new Measure<>(330.0, Dehumidifier.POWER_UNIT));
		assert this.decop.getCurrentPowerLevel().getData() == 330.0;
		this.statistics.updateStatistics();

		// 4. AdjustableCI via DehumidifierConnector
		assert this.daop.maxMode() == DehumidifierConnector.MAX_MODE;
		assert this.daop.currentMode() == DehumidifierConnector.MAX_MODE;
		assert this.daop.downMode();
		assert this.daop.currentMode() == DehumidifierConnector.MAX_MODE - 1;
		assert this.daop.upMode();
		assert this.daop.currentMode() == DehumidifierConnector.MAX_MODE;
		assert this.daop.setMode(3);
		assert this.daop.currentMode() == 3;
		assert Math.abs(this.daop.getModeConsumption(3) - 330.0) < 1e-6;
		assert !this.daop.suspended();
		assert this.daop.suspend();
		assert this.daop.suspended();
		// currentHumidity=65, targetHumidity=45 => delta=20 >= MAX_ADMISSIBLE_DELTA => emergency=1.0
		double em = this.daop.emergency();
		assert em >= 0.0 && em <= 1.0 && Math.abs(em - 1.0) < 1e-6;
		assert this.daop.resume();
		assert !this.daop.suspended();
		this.statistics.updateStatistics();

		this.dop.switchOff();
		assert !this.dop.on();
		this.statistics.statisticsReport(this);
	}

	@Override
	public synchronized void execute() throws Exception
	{
		if (this.isUnitTest) {
			this.runAllUnitTests();
		} else {
			ClocksServerOutboundPort csop = new ClocksServerOutboundPort(this);
			csop.publishPort();
			this.doPortConnection(
					csop.getPortURI(),
					ClocksServer.STANDARD_INBOUNDPORT_URI,
					ClocksServerConnector.class.getCanonicalName());
			AcceleratedClock ac = csop.getClock(CVMIntegrationTest.CLOCK_URI);
			this.doPortDisconnection(csop.getPortURI());
			csop.unpublishPort();

			Instant startInstant = ac.getStartInstant();
			Instant switchOnAt = startInstant.plusSeconds(SWITCH_ON_DELAY);
			Instant switchOffAt = startInstant.plusSeconds(SWITCH_OFF_DELAY);
			ac.waitUntilStart();

			long delayToOn = ac.nanoDelayUntilInstant(switchOnAt);
			long delayToOff = ac.nanoDelayUntilInstant(switchOffAt);
			AbstractComponent o = this;

			this.scheduleTaskOnComponent(
					new AbstractComponent.AbstractTask() {
						@Override
						public void run() {
							try {
								o.traceMessage("Dehumidifier switches on.\n");
								dop.switchOn();
							} catch (Throwable e) {
								e.printStackTrace();
							}
						}
					}, delayToOn, TimeUnit.NANOSECONDS);

			this.scheduleTaskOnComponent(
					new AbstractComponent.AbstractTask() {
						@Override
						public void run() {
							try {
								o.traceMessage("Dehumidifier switches off.\n");
								dop.switchOff();
							} catch (Throwable e) {
								e.printStackTrace();
							}
						}
					}, delayToOff, TimeUnit.NANOSECONDS);
		}
	}

	@Override
	public synchronized void finalise() throws Exception
	{
		this.doPortDisconnection(this.dop.getPortURI());
		this.doPortDisconnection(this.dicop.getPortURI());
		this.doPortDisconnection(this.decop.getPortURI());
		this.doPortDisconnection(this.daop.getPortURI());
		super.finalise();
	}

	@Override
	public synchronized void shutdown() throws ComponentShutdownException
	{
		try {
			this.dop.unpublishPort();
			this.dicop.unpublishPort();
			this.decop.unpublishPort();
			this.daop.unpublishPort();
		} catch (Throwable e) {
			throw new ComponentShutdownException(e);
		}
		super.shutdown();
	}
}
