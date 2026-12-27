/*
Title: Mystery of Silver Mountain Command Executor Class
Author: Chris Oxlade & Judy Tatchell
Translator: David Sarkies
Version: 1.31
Date: 27 December 2026
Source: https://archive.org/details/the-mystery-of-silver-mountain/mode/2up
*/

package command_process;

import java.util.logging.Logger;

import commands.Bail;
import commands.Break;
import commands.Climb;
import commands.Cross;
import commands.Cut;
import commands.Dive;
import commands.Drink;
import commands.Drop;
import commands.Eat;
import commands.Empty;
import commands.Enter;
import commands.Examine;
import commands.Feed;
import commands.Fill;
import commands.Give;
import commands.Insert;
import commands.Inventory;
import commands.Light;
import commands.Take;
import commands.Throw;
import commands.Tie;
import commands.Turn;
import commands.Unlock;
import commands.Use;
import commands.Water;
import commands.Wear;
import data.Constants;
import data.GameEntities;
import commands.Move;
import commands.Open;
import commands.Pay;
import commands.Plant;
import commands.Poison;
import commands.Reflect;
import commands.Remove;
import commands.Rig;
import commands.Ring;
import commands.Say;
import commands.Shift;
import commands.Show;
import commands.Swing;
import game.Game;
import game.Player;
import game.PostCommand;
import persistence.Persistence;

/**
 * The {@code CommandExecutor} is responsible for carrying out parsed and validated
 * commands issued by the player. It interprets the {@link ParsedCommand} type and
 * dispatches execution to the appropriate command handler (movement, item handling,
 * combat, persistence, etc.). It acts as the final stage of the command-processing
 * pipeline after parsing and validation.
 */
public class CommandExecutor {
	
	private static final Logger logger = Logger.getLogger(CommandExecutor.class.getName());
	
	/**
	 * Executes a player command within the context of the current {@link Game} state.
	 * <p>
	 * This method determines the category of the {@link ParsedCommand}, then delegates
	 * execution to the relevant command class such as {@link Move}, {@link ItemCommands},
	 * {@link Combat}, {@link Miscellaneous}, or {@link Persistence}.
	 * <p>
	 * Special cases, such as moving through a trapdoor, are also handled here.
	 *
	 * @param game    the current game instance containing rooms, items, and global state
	 * @param player  the player issuing the command
	 * @param command the parsed player command to be executed
	 * @return an {@link ActionResult} describing the outcome of the command execution,
	 *         including updated game state and feedback messages
	 */
	public ActionResult executeCommand(Game game,Player player,ParsedCommand command) {
		
		ActionResult result = new ActionResult(game,player,false);
		
		if (isCaughtByGhostGoblin(game,player.getRoom(),command.getVerbNumber())) {
			result = caughtByGhostGoblin(game,player);
		} else if (isCaughtByWizard(game,player.getRoom(),command.getVerbNumber())) {
			result = caughtByWizard(game,player);
		} else if (command.checkMoveState()) {
			logger.info("Moving");
			result = new Move().executeMove(game,player,command);
			bootsWorn(game);
		} else if (command.checkInventory()) {
			logger.info("Inventory");
			result = new Inventory(game,player).getInventory();
		} else if (command.checkTake()) {
			logger.info("Take");
			Take take = new Take(game,player,command);
			result = take.executeTake();
			carryingAmount(game,take);
		} else if (command.checkDrop()) {
			logger.info("Drop");
			result = new Drop(game,player,command).executeDrop();
			logger.info("Carrying "+game.countItemsCarrying()+" of "+Constants.INVENTORY_SPACE);
		} else if (command.checkExamine()) {
			logger.info("Examine");
			result = new Examine(game,player,command).executeExamine();
		} else if (command.checkGive()) {
			logger.info("Give");
			result = new Give(game,player,command).executeGive();
		} else if (command.checkSay()) {
			logger.info("Say");
			result = new Say(game,player,command).executeSay();
		} else if (command.checkWear()) {
			logger.info("Wear");
			result = new Wear(game,player,command).executeWear();
		} else if (command.checkTie()) {
			logger.info("Tie");
			result = new Tie(game,player,command).executeTie();
		} else if (command.checkClimb()) {
			logger.info("Climb");
			result = new Climb(game,player,command).executeClimb();
		} else if (command.checkUse()) {
			logger.info("Use");
			result = new Use(game,player,command).executeUse();
		} else if (command.checkOpen()) {
			logger.info("Open");
			result = new Open(game,player,command).executeOpen();
		} else if (command.checkLight()) {
			logger.info("Light");
			result = new Light(game,player,command).executeLight();
		} else if (command.checkFill()) {
			logger.info("Fill");
			result = new Fill(game,player,command).executeFill();
		} else if (command.checkPlant()) {
			logger.info("Plant");
			result = new Plant(game,player,command).executePlant();
		} else if (command.checkWater()) {
			logger.info("Water");
			result = new Water(game,player,command).executeWater();
		} else if (command.checkSwing()) {
			logger.info("Swing");
			result = new Swing(game,player,command).executeSwing();
		} else if (command.checkEmpty()) {
			logger.info("Empty");
			result = new Empty(game,player,command).executeEmpty();
		} else if (command.checkEnter()) {
			logger.info("Enter");
			result = new Enter(game,player,command).executeEnter();
		} else if (command.checkCross()) {
			logger.info("Cross");
			result = new Cross(game,player,command).executeCross();
		} else if (command.checkRemove()) {
			logger.info("Remove");
			result = new Remove(game,player,command).executeRemove();
		} else if (command.checkFeed()) {
			logger.info("Feed");
			result = new Feed(game,player,command).executeFeed();
		} else if (command.checkTurn()) {
			logger.info("Turn");
			result = new Turn(game,player,command).executeTurn();
		} else if (command.checkDive()) {
			logger.info("Dive");
			result = new Dive(game,player).executeDive();
		} else if (command.checkBail()) {
			logger.info("Bail");
			result = new Bail(game,player).executeBail();
		} else if (command.checkThrow()) {
			logger.info("Throw");
			result = new Throw(game,player,command).executeThrow();
		} else if (command.checkInsert()) {
			logger.info("Insert");
			result = new Insert(game,player,command).executeInsert();
		} else if (command.checkRig()) {
			logger.info("Rig");
			result = new Rig(game,player,command).executeRig();
		} else if (command.checkEat()) {
			logger.info("Eat");
			result = new Eat(game,player,command).executeEat();
		} else if (command.checkMove()) {
			logger.info("Move");
			result = new Shift(game,player,command).executeMove();
		} else if (command.checkRing()) {
			logger.info("Ring");
			result = new Ring(game,player,command).executeRing();
		} else if (command.checkCut()) {
			logger.info("Cut");
			result = new Cut(game,player,command).executeCut();
		} else if (command.checkShow()) {
			logger.info("Show");
			result = new Show(game,player,command).executeShow();
		} else if (command.checkUnlock()) {
			logger.info("Unlock");
			result = new Unlock(game,player,command).executeUnlock();
		} else if (command.checkDrink()) {
			logger.info("Drink");
			result = new Drink(game,player,command).executeDrink();
		} else if (command.checkPay()) {
			logger.info("Pay");
			result = new Pay(game,player,command).executePay();
		} else if (command.checkBreak()) {
			logger.info("Break");
			result = new Break(game,player,command).executeBreak();
		} else if (command.checkReflect()) {
			logger.info("Reflect");
			result = new Reflect(game,player).executeReflect();
		} else if (command.checkPoison()) {
			logger.info("Poison");
			result = new Poison(game,player,command).executePoison();
		} else if (command.checkSave()) {
			logger.info("Save");
			result = new Persistence(game,player,command).save();
		} else if (command.checkLoad()) {
			logger.info("Load");
			Persistence load = new Persistence(game,player,command);
			result = load.load();
		} else if (command.checkQuit()) {
			logger.info("Quit");
			result = new Persistence(game,player,command).quit();
		} else if (command.checkRestart()) {
			logger.info("Restart");
			result = new Persistence(game,player,command).restart();
		}
		PostCommand updates = new PostCommand(result,command);
		return updates.postUpdates();
	}
	
	/**
	 * Returns true if the player is caught by the ghost goblin
	 * 
     * @param game the current game state
 	 * @param verbNumber the value of the verb entered
 	 * @param roomNumber the room the player is in
	 * @return boolean
	 */
	private boolean isCaughtByGhostGoblin(Game game, int roomNumber, int verbNumber) {
		return roomNumber == GameEntities.ROOM_FALLEN_OAK &&
				game.getItem(GameEntities.FLAG_GHOST_FREE).getItemFlag() == 0 &&
				verbNumber != GameEntities.CMD_BLOW && verbNumber != GameEntities.CMD_MAKE &&
				verbNumber != GameEntities.CMD_RIG && verbNumber != GameEntities.CMD_LOAD &&
				verbNumber != GameEntities.CMD_SAVE && verbNumber != GameEntities.CMD_QUIT;
	}
	
    /**
     * Updates the state if caught by the ghost goblin
     *
     * @param game the current game state
     * @param player the player making the move
     * @return an {@link ActionResult} describing the outcome
     */
	private ActionResult caughtByGhostGoblin(Game game,Player player) {
		game.addMessage("The ghost of the goblin guardian has got you!", true, false);
		return new ActionResult(game,player, true);
	}
	
	/**
	 * Returns true if the player is caught by the wizard
	 * 
     * @param game the current game state
 	 * @param verbumber the value of the verb entered
 	 * @param roomNumber the room the player is in
	 * @return boolean
	 */
	private boolean isCaughtByWizard(Game game, int roomNumber, int verbNumber) {
		return roomNumber == GameEntities.ROOM_WIZARD_LAIR &&
				game.getItem(GameEntities.FLAG_WIZARD_DEAD).getItemFlag() == 0 &&
				verbNumber != GameEntities.CMD_SHOW && verbNumber != GameEntities.CMD_HOLD &&
				verbNumber != GameEntities.CMD_REFLECT && verbNumber != GameEntities.CMD_USE &&
				verbNumber != GameEntities.CMD_WITH && verbNumber != GameEntities.CMD_LOAD &&
				verbNumber != GameEntities.CMD_SAVE && verbNumber != GameEntities.CMD_QUIT;
	}
	
    /**
     * Updates the state if caught by the wizard
     *
     * @param game the current game state
     * @param player the player making the move
     * @return an {@link ActionResult} describing the outcome
     */
	private ActionResult caughtByWizard(Game game,Player player) {
		game.addMessage("The wizard has you in his glare!", true, false);
		return new ActionResult(game,player, true);
	}
	
    /**
     * Logs the wear status of the boots if worn and moving
     *
     * @param game the current game state
     */
	private void bootsWorn(Game game) {
		if (game.getItem(GameEntities.FLAG_WEARING_BOOTS).getItemFlag()==1) {
			logger.info("Boots worn "+game.getItem(GameEntities.FLAG_BOOT_WEAR_STATUS).getItemFlag()+" moves of 5");
		}
	}
	
    /**
     * Logs the number of items in inventory if taking is a success
     *
     * @param game the current game state
     */
	private void carryingAmount(Game game, Take take) {
		if (take.isSuccess()) {
			logger.info("Carrying "+game.countItemsCarrying()+" of "+Constants.INVENTORY_SPACE);
		}
	}
}

/* 3 December 2025 - Increased version number
 *                 - Removed all but move, save, load, quit & restart
 * 4 December 2025 - Added Class Title Back
 * 8 December 2025 - Increased version number
 * 9 December 2025 - Added Title
 * 20 January 2026 - Added Inventory command
 * 21 January 2026 - Completed inventory
 * 23 January 2026 - Passed Parsed Command through to take
 * 28 January 2026 - Added Drop command
 * 31 January 2026 - Added Examine, Pick, Give, Say
 * 1 February 2026 - Added call to examine class
 * 12 February 2026 - Added call to give class
 * 16 February 2026 - Removed pick
 * 19 February 2026 - Added executeSay
 * 22 February 2026 - Added wear command
 * 25 February 2026 - Added climb command
 * 28 February 2026 - Added use command
 * 3 March 2026 - Added Open command
 * 9 March 2026 - Added Light command
 * 13 March 2026 - Added Plant Command
 * 14 March 2026 - Added Water Command
 * 15 March 2026 - Added Swing & empty
 * 20 March 2026 - Added enter & cross
 * 22 March 2026 - Added remove & feed
 * 27 March 2026 - Added turn & dive
 * 1 April 2026 - Switch log comments for bail
 * 9 April 2026 - Added insert & rig
 * 20 April 2026 - Added ring & Cut
 * 27 April 2026 - Added Show & Burn
 * 1 May 2026 - Added remaining verbs
 * 7 May 2026 - Added Break (and others previously)
 * 25 May 2026 - Added check for caught by ghost goblin
 * 30 May 2026 - Added wizard glare blocker
 * 28 June 2026 - Added inventory counter to logger
 * 				- Added book status counter
 * 29 June 2026 - Moved the logging for wear status and carrying amount to separate methods
 * 9 July 2026 - Fixed so can use rig with ghost goblins
 * 27 December 2026 - Excluded more commands from the ghost goblin and wizard prevention
 */