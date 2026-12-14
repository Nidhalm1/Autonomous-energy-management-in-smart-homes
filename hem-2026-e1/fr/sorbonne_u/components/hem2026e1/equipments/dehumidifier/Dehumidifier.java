package fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier;

import fr.sorbonne_u.alasca.physical_data.Measure;
import fr.sorbonne_u.alasca.physical_data.TimedMeasure;
import fr.sorbonne_u.components.AbstractComponent;
import fr.sorbonne_u.components.annotations.OfferedInterfaces;
import fr.sorbonne_u.components.exceptions.ComponentShutdownException;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.connections.DehumidifierExternalControlJava4InboundPort;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.connections.DehumidifierInternalControlInboundPort;
import fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier.connections.DehumidifierUserJava4InboundPort;
import fr.sorbonne_u.exceptions.AssertionChecking;
import fr.sorbonne_u.exceptions.ImplementationInvariantException;
import fr.sorbonne_u.exceptions.InvariantException;
import fr.sorbonne_u.exceptions.PostconditionException;
import fr.sorbonne_u.exceptions.PreconditionException;

/**
 * Dehumidifier BCM4Java component (type "V": variable power consumption,
 * controlled on relative humidity).
 */
@OfferedInterfaces(offered = {
	DehumidifierUserJava4CI.class,
	DehumidifierInternalControlCI.class,
	DehumidifierExternalControlJava4CI.class
})
public class Dehumidifier
extends		AbstractComponent
implements	DehumidifierUserI,
			DehumidifierInternalControlI
{
	public static enum DehumidifierState
	{
		/** dehumidifier is on, monitoring humidity, compressor off. */
		ON,
		/** dehumidifier is actively extracting moisture. */
		DEHUMIDIFYING,
		/** dehumidifier is switched off. */
		OFF
	}

	public static boolean		VERBOSE = false;
	public static int			X_RELATIVE_POSITION = 0;
	public static int			Y_RELATIVE_POSITION = 0;

	public static final String	REFLECTION_INBOUND_PORT_URI = "Dehumidifier-RIP-URI";
	public static final String	USER_INBOUND_PORT_URI =
									"DEHUMIDIFIER-USER-INBOUND-PORT-URI";
	public static final String	INTERNAL_CONTROL_INBOUND_PORT_URI =
									"DEHUMIDIFIER-INTERNAL-CONTROL-INBOUND-PORT-URI";
	public static final String	EXTERNAL_CONTROL_INBOUND_PORT_URI =
									"DEHUMIDIFIER-EXTERNAL-CONTROL-INBOUND-PORT-URI";

	/** default target relative humidity: 50% RH. */
	protected static final Measure<Double>		STANDARD_TARGET_HUMIDITY =
									new Measure<>(50.0, HUMIDITY_UNIT);
	/** fake ambient humidity used in step 1 (before SIL simulation): 65% RH. */
	public static final TimedMeasure<Double>	FAKE_CURRENT_HUMIDITY =
									new TimedMeasure<>(
										new Measure<>(65.0, HUMIDITY_UNIT));

	protected DehumidifierUserJava4InboundPort				dip;
	protected DehumidifierInternalControlInboundPort		dicip;
	protected DehumidifierExternalControlJava4InboundPort	decip;

	protected DehumidifierState		currentState;
	protected TimedMeasure<Double>	targetHumidity;
	protected TimedMeasure<Double>	currentPowerLevel;

	protected static boolean implementationInvariants(Dehumidifier d)
	{
		assert d != null : new PreconditionException("d != null");
		boolean ret = true;
		ret &= AssertionChecking.checkImplementationInvariant(
				d.currentState != null,
				Dehumidifier.class, d, "currentState != null");
		ret &= AssertionChecking.checkImplementationInvariant(
				d.targetHumidity != null &&
					d.targetHumidity.getMeasurementUnit().equals(HUMIDITY_UNIT) &&
					d.targetHumidity.getData() >= MIN_TARGET_HUMIDITY.getData() &&
					d.targetHumidity.getData() <= MAX_TARGET_HUMIDITY.getData(),
				Dehumidifier.class, d, "targetHumidity in bounds");
		ret &= AssertionChecking.checkImplementationInvariant(
				d.currentPowerLevel != null &&
					d.currentPowerLevel.getMeasurementUnit().equals(POWER_UNIT) &&
					d.currentPowerLevel.getData() >= 0.0 &&
					d.currentPowerLevel.getData() <= MAX_POWER_LEVEL.getData(),
				Dehumidifier.class, d, "currentPowerLevel in bounds");
		return ret;
	}

	public static boolean staticInvariants()
	{
		boolean ret = true;
		ret &= DehumidifierExternalControlI.staticInvariants();
		ret &= AssertionChecking.checkStaticInvariant(
				REFLECTION_INBOUND_PORT_URI != null && !REFLECTION_INBOUND_PORT_URI.isEmpty(),
				Dehumidifier.class, "REFLECTION_INBOUND_PORT_URI valid");
		ret &= AssertionChecking.checkStaticInvariant(
				USER_INBOUND_PORT_URI != null && !USER_INBOUND_PORT_URI.isEmpty(),
				Dehumidifier.class, "USER_INBOUND_PORT_URI valid");
		ret &= AssertionChecking.checkStaticInvariant(
				INTERNAL_CONTROL_INBOUND_PORT_URI != null && !INTERNAL_CONTROL_INBOUND_PORT_URI.isEmpty(),
				Dehumidifier.class, "INTERNAL_CONTROL_INBOUND_PORT_URI valid");
		ret &= AssertionChecking.checkStaticInvariant(
				EXTERNAL_CONTROL_INBOUND_PORT_URI != null && !EXTERNAL_CONTROL_INBOUND_PORT_URI.isEmpty(),
				Dehumidifier.class, "EXTERNAL_CONTROL_INBOUND_PORT_URI valid");
		ret &= AssertionChecking.checkStaticInvariant(
				X_RELATIVE_POSITION >= 0 && Y_RELATIVE_POSITION >= 0,
				Dehumidifier.class, "positions >= 0");
		return ret;
	}

	protected static boolean invariants(Dehumidifier d)
	{
		assert d != null : new PreconditionException("d != null");
		boolean ret = staticInvariants();
		ret &= DehumidifierUserI.invariants(d);
		return ret;
	}

	protected Dehumidifier() throws Exception
	{
		this(USER_INBOUND_PORT_URI,
			 INTERNAL_CONTROL_INBOUND_PORT_URI,
			 EXTERNAL_CONTROL_INBOUND_PORT_URI);
	}

	protected Dehumidifier(
		String userInboundPortURI,
		String internalControlInboundPortURI,
		String externalControlInboundPortURI
		) throws Exception
	{
		super(1, 0);
		this.initialise(userInboundPortURI,
						internalControlInboundPortURI,
						externalControlInboundPortURI);
	}

	protected Dehumidifier(
		String reflectionInboundPortURI,
		String userInboundPortURI,
		String internalControlInboundPortURI,
		String externalControlInboundPortURI
		) throws Exception
	{
		super(reflectionInboundPortURI, 1, 0);
		this.initialise(userInboundPortURI,
						internalControlInboundPortURI,
						externalControlInboundPortURI);
	}

	protected void initialise(
		String userInboundPortURI,
		String internalControlInboundPortURI,
		String externalControlInboundPortURI
		) throws Exception
	{
		assert userInboundPortURI != null && !userInboundPortURI.isEmpty();
		assert internalControlInboundPortURI != null && !internalControlInboundPortURI.isEmpty();
		assert externalControlInboundPortURI != null && !externalControlInboundPortURI.isEmpty();

		this.currentState = DehumidifierState.OFF;
		this.targetHumidity = new TimedMeasure<>(
				new Measure<>(STANDARD_TARGET_HUMIDITY.getData(), HUMIDITY_UNIT));
		this.currentPowerLevel = new TimedMeasure<>(
				new Measure<>(MAX_POWER_LEVEL.getData(), POWER_UNIT));

		this.dip = new DehumidifierUserJava4InboundPort(userInboundPortURI, this);
		this.dip.publishPort();
		this.dicip = new DehumidifierInternalControlInboundPort(
				internalControlInboundPortURI, this);
		this.dicip.publishPort();
		this.decip = new DehumidifierExternalControlJava4InboundPort(
				externalControlInboundPortURI, this);
		this.decip.publishPort();

		if (VERBOSE) {
			this.tracer.get().setTitle("Dehumidifier component");
			this.tracer.get().setRelativePosition(X_RELATIVE_POSITION, Y_RELATIVE_POSITION);
			this.toggleTracing();
		}

		assert implementationInvariants(this) :
			new ImplementationInvariantException("Dehumidifier.implementationInvariants(this)");
		assert invariants(this) :
			new InvariantException("Dehumidifier.invariants(this)");
	}

	@Override
	public synchronized void shutdown() throws ComponentShutdownException
	{
		try {
			this.dip.unpublishPort();
			this.dicip.unpublishPort();
			this.decip.unpublishPort();
		} catch (Throwable e) {
			throw new ComponentShutdownException(e);
		}
		super.shutdown();
	}

	@Override
	public boolean on()
	{
		if (VERBOSE) {
			this.traceMessage("Dehumidifier returns its state: " + this.currentState + ".\n");
		}
		return this.currentState == DehumidifierState.ON ||
			   this.currentState == DehumidifierState.DEHUMIDIFYING;
	}

	@Override
	public void switchOn()
	{
		if (VERBOSE) {
			this.traceMessage("Dehumidifier switches on.\n");
		}
		assert !this.on() : new PreconditionException("!on()");

		this.currentState = DehumidifierState.ON;

		assert this.on() : new PostconditionException("on()");
	}

	@Override
	public void switchOff()
	{
		if (VERBOSE) {
			this.traceMessage("Dehumidifier switches off.\n");
		}
		assert this.on() : new PreconditionException("on()");

		this.currentState = DehumidifierState.OFF;

		assert !this.on() : new PostconditionException("!on()");
	}

	@Override
	public void setTargetHumidity(Measure<Double> target)
	{
		if (VERBOSE) {
			this.traceMessage("Dehumidifier sets target humidity to " + target + ".\n");
		}
		assert this.on() : new PreconditionException("on()");
		assert target != null && HUMIDITY_UNIT.equals(target.getMeasurementUnit()) :
			new PreconditionException("target != null && HUMIDITY_UNIT.equals(target.getMeasurementUnit())");
		assert target.getData() >= MIN_TARGET_HUMIDITY.getData() &&
			   target.getData() <= MAX_TARGET_HUMIDITY.getData() :
			new PreconditionException("target in [MIN_TARGET_HUMIDITY, MAX_TARGET_HUMIDITY]");

		this.targetHumidity = new TimedMeasure<>(
				new Measure<>(target.getData(), target.getMeasurementUnit()));

		assert this.getTargetHumidity().getMeasure().equals(target) :
			new PostconditionException("getTargetHumidity().getMeasure().equals(target)");
	}

	@Override
	public TimedMeasure<Double> getTargetHumidity()
	{
		if (VERBOSE) {
			this.traceMessage("Dehumidifier returns target humidity " + this.targetHumidity + ".\n");
		}
		assert this.on() : new PreconditionException("on()");
		return this.targetHumidity;
	}

	@Override
	public TimedMeasure<Double> getCurrentHumidity()
	{
		assert this.on() : new PreconditionException("on()");
		TimedMeasure<Double> ret = FAKE_CURRENT_HUMIDITY;
		if (VERBOSE) {
			this.traceMessage("Dehumidifier returns current humidity " + ret + ".\n");
		}
		return ret;
	}

	@Override
	public boolean dehumidifying()
	{
		if (VERBOSE) {
			this.traceMessage("Dehumidifier returns dehumidifying status: " +
							  (this.currentState == DehumidifierState.DEHUMIDIFYING) + ".\n");
		}
		assert this.on() : new PreconditionException("on()");
		return this.currentState == DehumidifierState.DEHUMIDIFYING;
	}

	@Override
	public void startDehumidifying()
	{
		if (VERBOSE) {
			this.traceMessage("Dehumidifier starts dehumidifying.\n");
		}
		assert this.on() : new PreconditionException("on()");
		assert !this.dehumidifying() : new PreconditionException("!dehumidifying()");

		this.currentState = DehumidifierState.DEHUMIDIFYING;

		assert this.dehumidifying() : new PostconditionException("dehumidifying()");
	}

	@Override
	public void stopDehumidifying()
	{
		if (VERBOSE) {
			this.traceMessage("Dehumidifier stops dehumidifying.\n");
		}
		assert this.on() : new PreconditionException("on()");
		assert this.dehumidifying() : new PreconditionException("dehumidifying()");

		this.currentState = DehumidifierState.ON;

		assert !this.dehumidifying() : new PostconditionException("!dehumidifying()");
	}

	@Override
	public Measure<Double> getMaxPowerLevel()
	{
		if (VERBOSE) {
			this.traceMessage("Dehumidifier returns max power level " + MAX_POWER_LEVEL + ".\n");
		}
		assert this.on() : new PreconditionException("on()");
		return MAX_POWER_LEVEL;
	}

	@Override
	public TimedMeasure<Double> getCurrentPowerLevel()
	{
		if (VERBOSE) {
			this.traceMessage("Dehumidifier returns current power level " +
							  this.currentPowerLevel + ".\n");
		}
		assert this.on() : new PreconditionException("on()");
		return this.currentPowerLevel;
	}

	@Override
	public void setCurrentPowerLevel(Measure<Double> powerLevel)
	{
		if (VERBOSE) {
			this.traceMessage("Dehumidifier sets power level to " + powerLevel + ".\n");
		}
		assert this.on() : new PreconditionException("on()");
		assert powerLevel != null &&
			   powerLevel.getData() >= 0.0 &&
			   powerLevel.getMeasurementUnit().equals(POWER_UNIT) :
			new PreconditionException("powerLevel valid");

		if (powerLevel.getData() <= MAX_POWER_LEVEL.getData()) {
			this.currentPowerLevel = new TimedMeasure<>(
					new Measure<>(powerLevel.getData(), POWER_UNIT));
		} else {
			this.currentPowerLevel = new TimedMeasure<>(
					new Measure<>(MAX_POWER_LEVEL.getData(), POWER_UNIT));
		}

		assert implementationInvariants(this) :
			new ImplementationInvariantException("Dehumidifier.implementationInvariants(this)");
	}
}
