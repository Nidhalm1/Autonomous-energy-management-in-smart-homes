package fr.sorbonne_u.components.hem2026e1.equipments.hem;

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

import fr.sorbonne_u.components.connectors.AbstractConnector;
import fr.sorbonne_u.components.hem2026.bases.AdjustableCI;
import fr.sorbonne_u.components.hem2026e1.equipments.internetBox.BoxConfigurationI;
import fr.sorbonne_u.components.hem2026e1.equipments.internetBox.BoxExternalControlJava4CI;
import fr.sorbonne_u.exceptions.PostconditionException;
import fr.sorbonne_u.exceptions.PreconditionException;

// -----------------------------------------------------------------------------
/**
 * The class <code>BoxConnector</code> *manually* implements a connector
 * bridging the gap between the given generic component interface
 * {@code AdjustableCI} and the actual component interface offered by the
 * internet box component {@code BoxExternalControlJava4CI}.
 *
 * <p><strong>Description</strong></p>
 *
 * <p>
 * The modes of {@code AdjustableCI} are exactly the modes of the Box:
 * 1 = STANDBY, 2 = WIFI and 3 = WIFI_AND_STORAGE (see
 * {@code BoxConfigurationI}). So this connector does not compute power
 * levels like {@code HeaterConnector}: it only reads and sets the mode of the
 * Box.
 * </p>
 * <p>
 * To suspend the Box, the connector puts it in mode 1 (STANDBY, the lowest
 * power) and remembers the mode it had before; to resume the Box, the
 * connector puts back this remembered mode.
 * </p>
 * <p>
 * If the Box is switched off, the methods that must change its mode
 * ({@code setMode}, {@code upMode}, {@code downMode} and {@code suspend})
 * do nothing and return false.
 * </p>
 *
 * <p><strong>Implementation Invariants</strong></p>
 *
 * <pre>
 * invariant	{@code modeBeforeSuspension >= 1 && modeBeforeSuspension <= MAX_MODE}
 * </pre>
 *
 * <p><strong>Invariants</strong></p>
 *
 * <pre>
 * invariant	{@code MAX_MODE > 0}
 * invariant	{@code SUSPENDED_MODE >= 1 && SUSPENDED_MODE <= MAX_MODE}
 * </pre>
 *
 * <p>Based on the Heater example by Jacques Malenfant.</p>
 *
 * <p>Created on : 2026-11-15</p>
 *
 * @author	Nidhal
 */
public class			BoxConnector
extends		AbstractConnector
implements	AdjustableCI
{
	// -------------------------------------------------------------------------
	// Constants and variables
	// -------------------------------------------------------------------------

	/** largest mode of the Box (3 = WIFI_AND_STORAGE).						*/
	public static final int		MAX_MODE = BoxConfigurationI.MAX_MODE;
	/** mode used when the Box is suspended (1 = STANDBY).					*/
	public static final int		SUSPENDED_MODE = BoxConfigurationI.MIN_MODE;

	/** true if the Box has been suspended, false otherwise.				*/
	protected boolean	isSuspended;
	/** mode of the Box just before it was suspended; used by
	 *  {@code resume()}.													*/
	protected int		modeBeforeSuspension;

	// -------------------------------------------------------------------------
	// Constructors
	// -------------------------------------------------------------------------

	/**
	 * create an instance of connector.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code true}	// no precondition.
	 * post	{@code !suspended()}
	 * </pre>
	 *
	 */
	public				BoxConnector()
	{
		super();
		this.isSuspended = false;
		this.modeBeforeSuspension = BoxConfigurationI.DEFAULT_MODE;
	}

	// -------------------------------------------------------------------------
	// Internal methods
	// -------------------------------------------------------------------------

	/**
	 * return the Box interface offered on the other side of this connector.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code true}	// no precondition.
	 * post	{@code return != null}
	 * </pre>
	 *
	 * @return	the Box interface offered on the other side of this connector.
	 */
	protected BoxExternalControlJava4CI	box()
	{
		return (BoxExternalControlJava4CI) this.offering;
	}

	// -------------------------------------------------------------------------
	// Methods
	// -------------------------------------------------------------------------

	/**
	 * @see fr.sorbonne_u.components.hem2026.bases.AdjustableCI#maxMode()
	 */
	@Override
	public int			maxMode() throws Exception
	{
		return MAX_MODE;
	}

	/**
	 * @see fr.sorbonne_u.components.hem2026.bases.AdjustableCI#upMode()
	 */
	@Override
	public boolean		upMode() throws Exception
	{
		assert	!this.suspended() : new PreconditionException("!suspended()");
		assert	this.currentMode() < this.maxMode() :
				new PreconditionException("currentMode() < maxMode()");

		try {
			if (!this.box().on()) {
				return false;
			}
			this.box().setMode(this.box().getMode() + 1);
		} catch(Exception e) {
			return false;
		}
		return true;
	}

	/**
	 * @see fr.sorbonne_u.components.hem2026.bases.AdjustableCI#downMode()
	 */
	@Override
	public boolean		downMode() throws Exception
	{
		assert	!this.suspended() : new PreconditionException("!suspended()");
		assert	this.currentMode() > 1 :
				new PreconditionException("currentMode() > 1");

		try {
			if (!this.box().on()) {
				return false;
			}
			this.box().setMode(this.box().getMode() - 1);
		} catch(Exception e) {
			return false;
		}
		return true;
	}

	/**
	 * @see fr.sorbonne_u.components.hem2026.bases.AdjustableCI#setMode(int)
	 */
	@Override
	public boolean		setMode(int modeIndex) throws Exception
	{
		assert	!this.suspended() : new PreconditionException("!suspended()");
		assert	modeIndex > 0 && modeIndex <= this.maxMode() :
				new PreconditionException(
						"modeIndex > 0 && modeIndex <= maxMode()");

		try {
			if (!this.box().on()) {
				return false;
			}
			this.box().setMode(modeIndex);
		} catch(Exception e) {
			return false;
		}
		return true;
	}

	/**
	 * @see fr.sorbonne_u.components.hem2026.bases.AdjustableCI#currentMode()
	 */
	@Override
	public int			currentMode() throws Exception
	{
		assert	!this.suspended() : new PreconditionException("!suspended()");

		int ret = this.box().getMode();

		assert	ret > 0 && ret <= this.maxMode() :
				new PostconditionException(
						"return > 0 && return <= maxMode()");

		return ret;
	}

	/**
	 * return the power of the Box in the mode {@code modeIndex}.
	 *
	 * <p><strong>Description</strong></p>
	 *
	 * <p>
	 * The value is in watts (the power unit of the Box), as in
	 * {@code HeaterConnector}.
	 * </p>
	 *
	 * @see fr.sorbonne_u.components.hem2026.bases.AdjustableCI#getModeConsumption(int)
	 */
	@Override
	public double		getModeConsumption(int modeIndex) throws Exception
	{
		assert	modeIndex > 0 && modeIndex <= this.maxMode() :
				new PreconditionException(
						"modeIndex > 0 && modeIndex <= maxMode()");

		double ret = BoxConfigurationI.modePower(modeIndex).getData();

		assert	ret >= 0.0 : new PostconditionException("return >= 0.0");

		return ret;
	}

	/**
	 * @see fr.sorbonne_u.components.hem2026.bases.AdjustableCI#suspended()
	 */
	@Override
	public boolean		suspended() throws Exception
	{
		return this.isSuspended;
	}

	/**
	 * suspend the Box: remember its current mode, then put it in mode 1
	 * (STANDBY, the lowest power).
	 *
	 * @see fr.sorbonne_u.components.hem2026.bases.AdjustableCI#suspend()
	 */
	@Override
	public boolean		suspend() throws Exception
	{
		assert	!this.suspended() : new PreconditionException("!suspended()");

		try {
			if (!this.box().on()) {
				return false;
			}
			this.modeBeforeSuspension = this.box().getMode();
			this.box().setMode(SUSPENDED_MODE);
			this.isSuspended = true;
		} catch(Exception e) {
			return false;
		}

		assert	this.suspended() : new PostconditionException("suspended()");

		return true;
	}

	/**
	 * resume the Box: put back the mode it had before {@code suspend()}; if
	 * the Box has been switched off in the meantime, only stop being
	 * suspended (the Box will start in its default mode when switched on).
	 *
	 * @see fr.sorbonne_u.components.hem2026.bases.AdjustableCI#resume()
	 */
	@Override
	public boolean		resume() throws Exception
	{
		assert	this.suspended() : new PreconditionException("suspended()");

		try {
			if (this.box().on()) {
				this.box().setMode(this.modeBeforeSuspension);
			}
			this.isSuspended = false;
		} catch(Exception e) {
			return false;
		}

		assert	!this.suspended() : new PostconditionException("!suspended()");

		return true;
	}

	/**
	 * return the degree of emergency of a resumption of the Box; it is
	 * always 0.0.
	 *
	 * <p><strong>Description</strong></p>
	 *
	 * <p>
	 * A suspended internet box creates no physical risk: there is no
	 * temperature to keep (like a heater) and no food to keep cold (like a
	 * fridge). In mode 1 (STANDBY), the router still works; only the WiFi and
	 * the network storage are stopped, so the user only loses some comfort.
	 * Hence the household energy manager can keep the Box suspended as long
	 * as it needs, and there is never an emergency to resume it.
	 * </p>
	 *
	 * @see fr.sorbonne_u.components.hem2026.bases.AdjustableCI#emergency()
	 */
	@Override
	public double		emergency() throws Exception
	{
		assert	this.suspended() : new PreconditionException("suspended()");

		double ret = 0.0;

		assert	ret >= 0.0 && ret <= 1.0 :
				new PostconditionException("return >= 0.0 && return <= 1.0");

		return ret;
	}
}
// -----------------------------------------------------------------------------
