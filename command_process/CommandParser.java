/*
Title: Mystery of Silver Mountain Command Parser
Author: Chris Oxlade & Judy Tatchell
Translator: David Sarkies
Version: 1.13
Date: 30 December 2026
Source: https://archive.org/details/the-mystery-of-silver-mountain/mode/2up
*/

package command_process;

import commands.Move;
import data.Constants;
import data.GameEntities;
import data.RawData;
import game.Game;

/**
 * CommandParser is responsible for parsing raw user input into structured
 * {@link ParsedCommand} objects that the game engine can interpret.
 * <p>
 * It handles normalization of shorthand commands, identification of verbs and nouns,
 * and special cases such as movement, eating, and looking at objects.
 */
public class CommandParser {
		
	private final CommandNormaliser normaliser;
	
	/**
	 * Constructs a new {@code CommandParser} with its own internal
	 * {@link CommandNormaliser}.
	 */
	public CommandParser() {
		normaliser = new CommandNormaliser();
	}
	
	/**
	 * Parses the raw input string into a {@link ParsedCommand}, performing
	 * normalization, verb/noun lookup, and context-sensitive adjustments.
	 *
	 * @param rawInput the raw user input string
	 * @param game the current game instance, used for item lookups and state checks
	 * @param room the current room identifier where the command is issued
	 * @return a fully parsed {@link ParsedCommand} instance
	 */
	public ParsedCommand parse(String rawInput, Game game, int room) {
		
		rawInput = normaliser.normalise(rawInput);
		rawInput = parseMovement(rawInput);
		rawInput = changeVerb(rawInput);
		String[] splitCommand = splitCommand(rawInput);
		int verbNumber = getVerbNumber(splitCommand[0]);
		splitCommand[1] = splitCommand[1].trim();
		int nounNumber = getNounNumber(splitCommand[1],verbNumber);
		ParsedCommand command = new ParsedCommand(verbNumber,nounNumber,splitCommand,rawInput);

		if (command.checkMoveState()) {
			command = parseMove(command,room);
		} 
		return command;
	}
	
	/**
	 * Splits a raw command string into verb and noun components.
	 * <p>
	 * Always returns an array of length 2. The first element is the verb,
	 * the second is the remainder (noun phrase or empty string).
	 *
	 * @param rawInput the normalized command string
	 * @return a two-element array: [verb, noun phrase]
	 */
	private String[] splitCommand(String rawInput) {
		
		String[] splitCommand = {"",""};
		String[] commands = rawInput.split(GameEntities.SPACE);
		splitCommand[0] = commands[0];
		
		if(commands.length>1) {
			splitCommand[1] = rawInput.substring(commands[0].length(),rawInput.length());
		}
		
		return splitCommand;
	}
	
	/**
	 * Changes verb to recognised verb
	 * 
	 * @param verb    The verb that may not be in the verb list
	 * @return        The verb in the verb list
	 */
	private String changeVerb(String rawInput) {
		String[] splitCommand = rawInput.split(GameEntities.SPACE);
		
		if (splitCommand[0].equals("play")) {
			String cutString = rawInput.substring(splitCommand[0].length());
			rawInput = "blow "+cutString;
		} else if (splitCommand[0].equals("look")) {
			String cutString = rawInput.substring(splitCommand[0].length());
			rawInput = "examine "+cutString;
		}
		return rawInput;
	}
	
	/**
	 * Retrieves the verb index corresponding to a given verb string.
	 * <p>
	 * Verbs are matched against the list provided by {@link RawData#getVerbs()}.
	 *
	 * @param verb the verb string to look up
	 * @return the verb number if found, otherwise {@code Constants.NUMBER_OF_VERBS + 1}
	 */
	private int getVerbNumber(String verb) {

		int verbNumber = Constants.NUMBER_OF_VERBS+1;
		int verbCount = 0;
				
		for (String command:RawData.getVerbs()) {
			verbCount ++;
			
			if (verb.equals(command)) {
				verbNumber = verbCount;
			}
		}
		
		return verbNumber;
	}
	
	/**
	 * Retrieves the noun index corresponding to a given noun string.
	 * <p>
	 * Handles single-word and multi-word nouns, as well as special cases such
	 * as directional movement commands.
	 *
	 * @param noun the noun string to look up
	 * @param verbNumber the associated verb number, used for context-sensitive resolution
	 * @return the noun number if found, otherwise -1
	 */
	private int getNounNumber(String noun,int verbNumber) {
		
		int nounNumber = Constants.NUMBER_OF_NOUNS+1;
		
		noun = handleMultiple(noun);
		
		if (noun.length()>1) {
			int nounCount = 0;
			for (String command:RawData.getNouns()) {
				nounCount ++;
				if (noun.equals(command)) {
					nounNumber = nounCount;
				}
			}
		} else {
			nounNumber = -1;
			if(verbNumber>0 && verbNumber<7) {
				nounNumber = new Move().parseSingleDirection(nounNumber, verbNumber);
			} 
		}
				
		return nounNumber;
	}
			
	/**
	 * Delegates movement command parsing to the {@link Move} class.
	 *
	 * @param command the parsed command to refine
	 * @param room the current room identifier
	 * @return the updated {@link ParsedCommand} after movement parsing
	 */
	private ParsedCommand parseMove(ParsedCommand command,int room) {
		return new Move().normaliseMoveCommand(command, room);
	}
		
	/**
	 * Helper class that normalizes shorthand or alternative user inputs
	 * into canonical command forms.
	 */
	private class CommandNormaliser {
		
		/**
		 * Converts shorthand, synonyms, or alternate command forms into
		 * normalized commands understood by the parser.
		 * <p>
		 * For example, "u" or "up" become "go up", "north" becomes "n", etc.
		 *
		 * @param input the raw user input
		 * @return the normalized command string
		 */
		public String normalise(String input) {
			input = input.toLowerCase();			
			return input;
		}
	}
	
	/**
	 * Ensures the movement commands come out as "n","s","e" or "w"
	 * Changes "u" & "d" to "n" & "s" respectively
	 *
	 * @param command the input command string
	 * @return the normalized movement command string
	 */
	public String parseMovement(String command) {
		
		String[] splitCommand = splitCommand(command);
		
		if (splitCommand[0].trim().equals("go")) {
			command = splitCommand[1].trim();
		}
		
		if (command.equals("north")) {
			command = "n";
		} else if (command.equals("south")) {
			command = "s";
		} else if (command.equals("east")) {
			command = "e";
		} else if (command.equals("west")) {
			command = "w";
		} else if (command.equals("up")) {
			command = "u";
		} else if (command.equals("down")) {
			command = "d";
		}		
		return command;
	}
	
	/**
	 * Checks if the noun can be entered as a plural or single
	 * if so, converts it to single
	 *
	 * @param command the noun string 
	 * @return the command
	 */
	private String handleMultiple(String command) {
	
		if (command.equals(GameEntities.INSCRIPTIONS)) {
			command = GameEntities.INSCRIPTION;
		} else if (command.equals(GameEntities.GRAVESTONES)) {
			command = GameEntities.GRAVESTONE;
		} else if (command.equals(GameEntities.KITCHEN)) {
			command = GameEntities.KITCHENS;
		} else if (command.equals(GameEntities.GRARG)) {
			command = GameEntities.GRARGS;
		} else if (command.equals(GameEntities.TREE)) {
			command = GameEntities.TREES;
		}  else if (command.equals(GameEntities.REED)) {
			command = GameEntities.REEDS;
		} else if (command.equals(GameEntities.CASK)) {
			command = GameEntities.CASKS;
		} else if (command.equals(GameEntities.RING)) {
			command = GameEntities.RINGS;
		} else if (command.equals(GameEntities.SACK)) {
			command = GameEntities.SACKS;
		} else if (command.equals(GameEntities.WATERWHEEL)) {
			command = GameEntities.WHEEL;
		} else if (command.equals(GameEntities.SEED)) {
			command = GameEntities.SEEDS;
		} else if (command.equals(GameEntities.CUPBOARDS)) {
			command = GameEntities.CUPBOARD;
		} 
		
		return command;
	}
}

/* 3 December 2025 - Created File
 * 5 December 2025 - Removed game specific code
 * 6 December 2025 - Removed coded command
 * 8 December 2025 - Increased version number
 * 9 December 2025 - Added title
 * 25 December 2025 - Removed commands not being used
 * 4 January 2026 - Added parsing of movement commands
 * 17 January 2026 - Removed section where up & down and being converted to north & south
 * 10 May 2026 - Added verb update for play (to blow)
 * 1 July 2026 - Added look command
 * 6 July 2026 - Fixed non-recognition of multi-word nouns
 * 30 July 2026 - Added convertor for plural to singular
 * 2 August 2026 - Increased invalid noun number by one
 * 5 August 2026 - Added extras for kitchen and grarg multiples
 * 27 December 2026 - Added multiples for trees, casks, reeds and rings
 * 30 December 2026 - Added multiples for cupboard
 */