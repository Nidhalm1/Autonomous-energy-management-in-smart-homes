package fr.sorbonne_u.components.hem2026e1.equipments.internetBox;

// Copyright Jacques Malenfant, Sorbonne Universite.
// Jacques.Malenfant@lip6.fr
//
// This software is a computer program whose purpose is to provide a
// basic component programming model to program with components
// real time distributed applications in the Java programming language.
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
import fr.sorbonne_u.alasca.physical_data.TimedMeasure;
import fr.sorbonne_u.exceptions.AssertionChecking;
import fr.sorbonne_u.exceptions.PreconditionException;

// -----------------------------------------------------------------------------
/**
 * The interface <code>BoxExternalControlI</code> declares the
 * signatures of service implementations accessible to the external controller.
 *
 * <p><strong>Description</strong></p>
 *
 * <p>
 * The power of the Box is not set directly: the external controller (and the
 * user) choose a mode with {@code setMode}, and the power is the power of
 * this mode (see {@code BoxConfigurationI.modePower}).
 * </p>
 *
 * <p><strong>Invariants</strong></p>
 *
 * <pre>
 * invariant	{@code getMode() >= MIN_MODE && getMode() <= MAX_MODE}
 * invariant	{@code !on() || getCurrentPowerLevel().getData() <= getMaxPowerLevel().getData()}
 * invariant	{@code !on() || getCurrentPowerLevel().getData() == BoxConfigurationI.modePower(getMode()).getData()}
 * </pre>
 *
 * <p>Based on the Heater example by Jacques Malenfant.</p>
 *
 * <p>Created on : 2026-11-15</p>
 *
 * @author	Nidhal
 */
public interface		BoxExternalControlI
extends		BoxStateI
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
	 * @return	true if the static invariants are observed, false otherwise.
	 */
	public static boolean	staticInvariants()
	{
		boolean ret = true;
		ret &= BoxStateI.staticInvariants();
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
	 * @param instance		instance to be tested.
	 * @return				true if the invariants are observed, false otherwise.
	 */
	public static boolean	invariants(BoxExternalControlI instance)
	{
		assert instance != null : new PreconditionException("instance != null");

		boolean ret = true;
		ret &= BoxExternalControlI.staticInvariants();
		ret &= AssertionChecking.checkInvariant(
				instance.getMode() >= MIN_MODE && instance.getMode() <= MAX_MODE,
				BoxExternalControlI.class, instance,
				"getMode() >= MIN_MODE && getMode() <= MAX_MODE");
		ret &= AssertionChecking.checkInvariant(
				!instance.on() || instance.getCurrentPowerLevel().getData() <=
									instance.getMaxPowerLevel().getData(),
				BoxExternalControlI.class, instance,
				"!on() || getCurrentPowerLevel().getData() <= "
				+ "getMaxPowerLevel().getData()");
		ret &= AssertionChecking.checkInvariant(
				!instance.on() ||
					instance.getCurrentPowerLevel().getData().doubleValue() ==
						BoxConfigurationI.modePower(instance.getMode()).
													getData().doubleValue(),
				BoxExternalControlI.class, instance,
				"!on() || getCurrentPowerLevel().getData() == "
				+ "BoxConfigurationI.modePower(getMode()).getData()");
		return ret;
	}

	// -------------------------------------------------------------------------
	// Signatures
	// -------------------------------------------------------------------------

	/**
	 * return the maximum power of the Box in the power unit used by the
	 * Box.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code on()}
	 * post	{@code return != null && return.getData() > 0.0 && return.getMeasurementUnit().equals(POWER_UNIT)}
	 * </pre>
	 *
	 * @return				the maximum power of the Box in the power unit used by the Box.
	 */
	public Measure<Double>	getMaxPowerLevel();

	/**
	 * return the current power level of the Box in the power unit used by
	 * the Box; it is the power of the current mode.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code on()}
	 * post	{@code return != null && return.getMeasure().getMeasurementUnit().equals(POWER_UNIT)}
	 * post	{@code return.getMeasure().getData() >= 0.0 && return.getMeasure().getData() <= getMaxPowerLevel().getData()}
	 * post	{@code return.getMeasure().getData() == BoxConfigurationI.modePower(getMode()).getData()}
	 * </pre>
	 *
	 * @return				the current power level of the Box.
	 */
	public TimedMeasure<Double>	getCurrentPowerLevel();

	/**
	 * return the current mode of the Box; the Box keeps its mode when it is
	 * switched off.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code true}	// no precondition.
	 * post	{@code return >= MIN_MODE && return <= MAX_MODE}
	 * </pre>
	 *
	 * @return				the current mode of the Box.
	 */
	public int			getMode();

	/**
	 * set the mode of the Box; the power of the Box becomes the power of
	 * this mode.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code on()}
	 * pre	{@code mode >= MIN_MODE && mode <= MAX_MODE}
	 * post	{@code getMode() == mode}
	 * post	{@code getCurrentPowerLevel().getMeasure().getData() == BoxConfigurationI.modePower(mode).getData()}
	 * </pre>
	 *
	 * @param mode			the new mode of the Box.
	 */
	public void			setMode(int mode);
}
// -----------------------------------------------------------------------------
