package de.voomdoon.util.cli.args;

import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import de.voomdoon.util.cli.args.exception.argument.MissingCliArgumentException;
import de.voomdoon.util.cli.args.exception.option.CliOptionException;
import de.voomdoon.util.cli.args.exception.option.MissingCliOptionException;
import de.voomdoon.util.cli.args.exception.option.MissingCliOptionValueException;

//FIXME fail on unknown option

/**
 * Accessor for CLi arguments and options.
 *
 * @author André Schulz
 *
 * @since 0.1.0
 */
public class Arguments {

	/**
	 * Where the validation bypass option is recognized.
	 *
	 * @author André Schulz
	 *
	 * @since 0.2.0
	 */
	public enum BypassOptionDetection {

		/**
		 * Also after positional or unknown arguments.
		 *
		 * @since 0.2.0
		 */
		ANYWHERE,

		/**
		 * Only among the options preceding positional and unknown arguments.
		 *
		 * @since 0.2.0
		 */
		LEADING
	}

	/**
	 * Remaining positional arguments.
	 *
	 * @since 0.1.0
	 */
	private LinkedList<String> args;

	/**
	 * Values indexed by their {@link Option}.
	 *
	 * @since 0.1.0
	 */
	private Map<Option, String> optionValues;

	/**
	 * Creates parsed command line arguments.
	 *
	 * @param args
	 *            command line arguments as {@link String} array
	 * @param options
	 *            {@link Set} of {@link Option}
	 * @throws CliOptionException
	 *             If an option is missing or an option value is missing.
	 * @since 0.1.0
	 */
	public Arguments(String[] args, Set<Option> options) throws CliOptionException {
		this(args, options, null);
	}

	/**
	 * Creates parsed command line arguments.
	 *
	 * @param args
	 *            command line arguments as {@link String} array
	 * @param options
	 *            {@link Set} of {@link Option}
	 * @param validationBypassOption
	 *            {@link Option} (e.g. help) that skips the check for mandatory options if supplied, may be {@code null}
	 * @throws CliOptionException
	 *             If an option is missing (unless bypassed) or an option value is missing.
	 * @since 0.2.0
	 */
	public Arguments(String[] args, Set<Option> options, Option validationBypassOption) throws CliOptionException {
		this(args, options, validationBypassOption, BypassOptionDetection.LEADING);
	}

	/**
	 * Creates parsed command line arguments.
	 *
	 * @param args
	 *            command line arguments as {@link String} array
	 * @param options
	 *            {@link Set} of {@link Option}
	 * @param validationBypassOption
	 *            {@link Option} (e.g. help) that skips the check for mandatory options if supplied, may be {@code null}
	 * @param bypassOptionDetection
	 *            {@link BypassOptionDetection} of the bypass option
	 * @throws CliOptionException
	 *             If an option is missing (unless bypassed) or an option value is missing.
	 * @since 0.2.0
	 */
	public Arguments(String[] args, Set<Option> options, Option validationBypassOption,
			BypassOptionDetection bypassOptionDetection) throws CliOptionException {
		this.args = new LinkedList<>(Arrays.asList(args));

		parseOptions(options);

		if (bypassOptionDetection == BypassOptionDetection.ANYWHERE && validationBypassOption != null
				&& this.args.contains("--" + validationBypassOption.longName())) {
			optionValues.put(validationBypassOption, "true");
		}

		if (validationBypassOption == null || !hasOption(validationBypassOption)) {
			validate(options);
		}
	}

	/**
	 * Returns the value supplied for an option.
	 *
	 * @param option
	 *            {@link Option}
	 * @return {@link Optional} of {@link String}
	 * @since 0.1.0
	 */
	public Optional<String> getOptionValue(Option option) {
		return Optional.ofNullable(optionValues.get(option));
	}

	/**
	 * Reports whether an option was supplied.
	 *
	 * @param option
	 *            {@link Option}
	 * @return {@code true} or {@code false}
	 * @since 0.1.0
	 */
	public boolean hasOption(Option option) {
		return getOptionValue(option).isPresent();
	}

	/**
	 * Removes and returns all remaining positional arguments.
	 *
	 * @return {@link List} of all remaining arguments
	 * @since 0.1.0
	 */
	public List<String> pollAllArgs() {
		List<String> remaining = List.copyOf(args);
		args.clear();

		return remaining;
	}

	/**
	 * Removes and returns the next positional argument.
	 *
	 * @param name
	 *            name of the argument
	 * @return {@link String}
	 * @throws MissingCliArgumentException
	 *             if no positional argument remains
	 * @since 0.1.0
	 */
	public String pollArg(String name) throws MissingCliArgumentException {
		if (args.isEmpty()) {
			throw new MissingCliArgumentException(name);
		}

		return args.poll();
	}

	/**
	 * @param options
	 *            {@link Set} of {@link Option}
	 * @throws CliOptionException
	 * 
	 * @since 0.1.0
	 */
	private void parseOptions(Set<Option> options) throws CliOptionException {
		Map<String, Option> longNameOptions = options.stream()
				.collect(Collectors.toMap(Option::longName, Function.identity()));

		optionValues = new HashMap<>();

		while (!args.isEmpty()) {
			String arg = args.peek();

			if (arg.startsWith("--")) {
				Option option = longNameOptions.get(arg.substring(2));

				if (option != null) {
					parseOptionValue(option);
				} else {
					return;
				}
			} else {
				return;
			}
		}
	}

	/**
	 * @param option
	 * @throws CliOptionException
	 * @since 0.1.0
	 */
	private void parseOptionValue(Option option) throws CliOptionException {
		args.poll();

		if (option.hasValue()) {
			if (!args.isEmpty()) {
				optionValues.put(option, args.poll());
			} else {
				throw new MissingCliOptionValueException(option);
			}
		} else {
			optionValues.put(option, "true");
		}
	}

	/**
	 * @param options
	 *            {@link Set} of {@link Option}
	 * @throws MissingCliOptionException
	 *             if a mandatory option is missing
	 * @since 0.1.0
	 */
	private void validate(Set<Option> options) throws MissingCliOptionException {
		for (Option option : options) {
			if (option.mandatory() && !hasOption(option)) {
				throw new MissingCliOptionException(option);
			}
		}
	}
}
