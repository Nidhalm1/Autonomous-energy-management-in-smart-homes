package fr.sorbonne_u.components.hem2026e1.equipments.internetBox;

// Copyright Jacques Malenfant, Sorbonne Universite.
// Jacques.Malenfant@lip6.fr
//
// This software is a computer program whose purpose is to provide a
// basic component programming model to program with components
// distributed applications in the Java programming language.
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

import fr.sorbonne_u.alasca.physical_data.Measure;
import fr.sorbonne_u.alasca.physical_data.MeasurementUnit;
import fr.sorbonne_u.exceptions.AssertionChecking;
import fr.sorbonne_u.exceptions.PreconditionException;

// -----------------------------------------------------------------------------
/**
 * The interface <code>BoxConfigurationI</code> defines configuration
 * information for the Box component.
 *
 * <p><strong>Description</strong></p>
 *
 * <p>
 * The internet box is a simple appliance (type "S"): its power consumption
 * depends only on its current mode. It has three modes:
 * </p>
 * <ol>
 * <li>{@code 1} = STANDBY: only the router is on ({@code MODE_1_POWER}).</li>
 * <li>{@code 2} = WIFI: the router and the WiFi are on
 *     ({@code MODE_2_POWER}); this is the default mode.</li>
 * <li>{@code 3} = WIFI_AND_STORAGE: the router, the WiFi and the network
 *     storage are on ({@code MODE_3_POWER}).</li>
 * </ol>
 *
 * <p><strong>Invariants</strong></p>
 *
 * <pre>
 * invariant	{@code POWER_UNIT != null}
 * invariant	{@code TENSION_UNIT != null}
 * invariant	{@code MODE_1_POWER != null && MODE_2_POWER != null && MODE_3_POWER != null}
 * invariant	{@code MODE_1_POWER.getMeasurementUnit().equals(POWER_UNIT) && MODE_2_POWER.getMeasurementUnit().equals(POWER_UNIT) && MODE_3_POWER.getMeasurementUnit().equals(POWER_UNIT)}
 * invariant	{@code 0.0 < MODE_1_POWER.getData() && MODE_1_POWER.getData() < MODE_2_POWER.getData() && MODE_2_POWER.getData() < MODE_3_POWER.getData()}
 * invariant	{@code MIN_MODE == 1 && MIN_MODE <= DEFAULT_MODE && DEFAULT_MODE <= MAX_MODE}
 * invariant	{@code MAX_POWER_LEVEL != null && MAX_POWER_LEVEL.getMeasurementUnit().equals(POWER_UNIT) && MAX_POWER_LEVEL.getData() > 0.0}
 * invariant	{@code MAX_POWER_LEVEL.getData() == modePower(MAX_MODE).getData()}
 * invariant	{@code TENSION != null && TENSION.getMeasurementUnit().equals(TENSION_UNIT) && TENSION.getData() == 220.0}
 * </pre>
 *
 * <p>Based on the Heater example by Jacques Malenfant.</p>
 *
 * <p>Created on : 2026-11-15</p>
 *
 * @author	Nidhal
 */
public interface		BoxConfigurationI
{
	// -------------------------------------------------------------------------
	// Constants
	// -------------------------------------------------------------------------

	/** measurement unit for power used in this appliance.					*/
	public static final MeasurementUnit	POWER_UNIT = MeasurementUnit.WATTS;
	/** measurement unit for tension used in this appliance.				*/
	public static final MeasurementUnit	TENSION_UNIT = MeasurementUnit.VOLTS;

	/** power of the Box in mode 1 (STANDBY: router only).					*/
	public static final Measure<Double>	MODE_1_POWER =
											new Measure<>(5.0, POWER_UNIT);
	/** power of the Box in mode 2 (WIFI: router + WiFi).					*/
	public static final Measure<Double>	MODE_2_POWER =
											new Measure<>(10.0, POWER_UNIT);
	/** power of the Box in mode 3 (WIFI_AND_STORAGE: router + WiFi +
	 *  network storage).													*/
	public static final Measure<Double>	MODE_3_POWER =
											new Measure<>(15.0, POWER_UNIT);

	/** smallest mode of the Box (STANDBY).									*/
	public static final int				MIN_MODE = 1;
	/** largest mode of the Box (WIFI_AND_STORAGE).							*/
	public static final int				MAX_MODE = 3;
	/** mode of the Box just after it is switched on (WIFI).				*/
	public static final int				DEFAULT_MODE = 2;

	/** max power level of the Box, in the power measurement unit used
	 *  by the Box; it is the power of the largest mode.					*/
	public static final Measure<Double>	MAX_POWER_LEVEL = MODE_3_POWER;
	/** operating voltage of the Box, in the tension measurement unit
	 *  used by the Box.													*/
	public static final Measure<Double>	TENSION =
											new Measure<>(220.0, TENSION_UNIT);

	// -------------------------------------------------------------------------
	// Static methods
	// -------------------------------------------------------------------------

	/**
	 * return the power of the Box when it is in the mode {@code mode}.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code mode >= MIN_MODE && mode <= MAX_MODE}
	 * post	{@code return != null && return.getMeasurementUnit().equals(POWER_UNIT)}
	 * </pre>
	 *
	 * @param mode	a mode of the Box.
	 * @return		the power of the Box in the mode {@code mode}.
	 */
	public static Measure<Double>	modePower(int mode)
	{
		assert	mode >= MIN_MODE && mode <= MAX_MODE :
				new PreconditionException(
						"mode >= MIN_MODE && mode <= MAX_MODE");

		switch (mode) {
		case 1:		return MODE_1_POWER;
		case 2:		return MODE_2_POWER;
		default:	return MODE_3_POWER;
		}
	}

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
		ret &= AssertionChecking.checkStaticInvariant(
				POWER_UNIT != null,
				BoxConfigurationI.class,
				"POWER_UNIT != null");
		ret &= AssertionChecking.checkStaticInvariant(
				TENSION_UNIT != null,
				BoxConfigurationI.class,
				"TENSION_UNIT != null");
		ret &= AssertionChecking.checkStaticInvariant(
				MODE_1_POWER != null && MODE_2_POWER != null &&
													MODE_3_POWER != null,
				BoxConfigurationI.class,
				"MODE_1_POWER != null && MODE_2_POWER != null && "
				+ "MODE_3_POWER != null");
		ret &= AssertionChecking.checkStaticInvariant(
				MODE_1_POWER.getMeasurementUnit().equals(POWER_UNIT) &&
					MODE_2_POWER.getMeasurementUnit().equals(POWER_UNIT) &&
					MODE_3_POWER.getMeasurementUnit().equals(POWER_UNIT),
				BoxConfigurationI.class,
				"MODE_1_POWER.getMeasurementUnit().equals(POWER_UNIT) && "
				+ "MODE_2_POWER.getMeasurementUnit().equals(POWER_UNIT) && "
				+ "MODE_3_POWER.getMeasurementUnit().equals(POWER_UNIT)");
		ret &= AssertionChecking.checkStaticInvariant(
				0.0 < MODE_1_POWER.getData() &&
					MODE_1_POWER.getData() < MODE_2_POWER.getData() &&
					MODE_2_POWER.getData() < MODE_3_POWER.getData(),
				BoxConfigurationI.class,
				"0.0 < MODE_1_POWER.getData() && MODE_1_POWER.getData() < "
				+ "MODE_2_POWER.getData() && MODE_2_POWER.getData() < "
				+ "MODE_3_POWER.getData()");
		ret &= AssertionChecking.checkStaticInvariant(
				MIN_MODE == 1 && MIN_MODE <= DEFAULT_MODE &&
												DEFAULT_MODE <= MAX_MODE,
				BoxConfigurationI.class,
				"MIN_MODE == 1 && MIN_MODE <= DEFAULT_MODE && "
				+ "DEFAULT_MODE <= MAX_MODE");
		ret &= AssertionChecking.checkStaticInvariant(
				MAX_POWER_LEVEL != null &&
					MAX_POWER_LEVEL.getMeasurementUnit().equals(POWER_UNIT) &&
					MAX_POWER_LEVEL.getData() > 0.0,
				BoxConfigurationI.class,
				"MAX_POWER_LEVEL != null && MAX_POWER_LEVEL.getMeasurementUnit()."
				+ "equals(POWER_UNIT) && MAX_POWER_LEVEL.getData() > 0.0");
		ret &= AssertionChecking.checkStaticInvariant(
				MAX_POWER_LEVEL.getData().doubleValue() ==
								modePower(MAX_MODE).getData().doubleValue(),
				BoxConfigurationI.class,
				"MAX_POWER_LEVEL.getData() == modePower(MAX_MODE).getData()");
		ret &= AssertionChecking.checkStaticInvariant(
				TENSION != null && TENSION.getMeasurementUnit().equals(TENSION_UNIT) && TENSION.getData() == 220.0,
				BoxConfigurationI.class,
				"TENSION != null && TENSION.getMeasurementUnit().equals(TENSION_UNIT) && TENSION.getData() == 220.0");
		return ret;
	}
}
// -----------------------------------------------------------------------------
