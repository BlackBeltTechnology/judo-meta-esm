/*-
 * #%L
 * Judo :: Esm :: Model :: Eclipse plugin
 * %%
 * Copyright (C) 2018 - 2022 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */
package hu.blackbelt.judo.meta.esm.runtime;

import static java.util.Collections.emptyList;

import hu.blackbelt.epsilon.runtime.execution.impl.LogLevel;
import hu.blackbelt.epsilon.runtime.execution.impl.StringBuilderLogger;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.eclipse.core.runtime.Status;
import org.eclipse.emf.common.command.BasicCommandStack;
import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.transaction.RecordingCommand;
import org.eclipse.emf.transaction.ResourceSetChangeEvent;
import org.eclipse.emf.transaction.ResourceSetListenerImpl;
import org.eclipse.emf.transaction.RollbackException;
import org.eclipse.emf.transaction.TransactionalCommandStack;
import org.eclipse.emf.transaction.TransactionalEditingDomain;
import org.eclipse.emf.transaction.impl.InternalTransaction;
import org.eclipse.emf.transaction.impl.InternalTransactionalEditingDomain;

/**
 * Groups ESM model changes into named EMF transactions with undo, redo and an optional EVL
 * validation gate. Existing {@link EsmUtils} operations stay transaction-free and can be
 * composed inside {@link #execute(String, Runnable)}.
 */
public final class EsmEditingSession implements AutoCloseable {

    public enum Validation {
        OFF,
        FAIL
    }

    /** Raised when the EVL gate rejects a transaction. */
    public static final class ValidationException extends RuntimeException {
        private ValidationException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    private static final class Step {
        private final String comment;
        private final List<Step> children = new ArrayList<>();
        private Command command;

        private Step(String comment) {
            this.comment = comment;
        }

        private void appendComments(List<String> result, int depth) {
            result.add(depth == 0 ? comment : "  ".repeat(depth) + "- " + comment);
            children.forEach(child -> child.appendComments(result, depth + 1));
        }
    }

    private final EsmModel model;
    private final Resource primaryResource;
    private final TransactionalEditingDomain domain;
    private final TransactionalCommandStack commandStack;
    private final boolean ownsDomain;
    private final List<Step> appliedSteps = new ArrayList<>();
    private final Deque<Step> redoSteps = new ArrayDeque<>();
    private final ThreadLocal<Step> activeStep = new ThreadLocal<>();
    private final ThreadLocal<String> validationFailure = new ThreadLocal<>();
    private Validation validation = Validation.OFF;

    private final ResourceSetListenerImpl validationListener = new ResourceSetListenerImpl() {
        @Override
        public boolean isPrecommitOnly() {
            return true;
        }

        @Override
        public Command transactionAboutToCommit(ResourceSetChangeEvent event) throws RollbackException {
            if (validation == Validation.OFF || event.getTransaction().getParent() != null) {
                return null;
            }
            StringBuilderLogger logger = new StringBuilderLogger(LogLevel.ERROR);
            try {
                EsmEpsilonValidator.validateEsm(
                    logger,
                    model,
                    EsmEpsilonValidator.calculateEsmValidationScriptURI(),
                    emptyList(),
                    null
                );
                return null;
            } catch (Exception exception) {
                String message = logger.getBuffer();
                if (message == null || message.isBlank()) {
                    message = exception.getMessage();
                }
                if (message == null || message.isBlank()) {
                    message = "ESM validation failed";
                }
                validationFailure.set(message);
                throw new RollbackException(Status.error(message, exception));
            }
        }
    };

    private EsmEditingSession(EsmModel model, TransactionalEditingDomain domain, boolean ownsDomain) {
        this.model = Objects.requireNonNull(model, "model");
        this.primaryResource = model.getResource();
        this.domain = Objects.requireNonNull(domain, "domain");
        this.commandStack = (TransactionalCommandStack) domain.getCommandStack();
        this.ownsDomain = ownsDomain;
        domain.addResourceSetListener(validationListener);
    }

    /** Creates a standalone editing session for a model. */
    public static EsmEditingSession create(EsmModel model) {
        TransactionalEditingDomain domain = TransactionalEditingDomain.Factory.INSTANCE
            .createEditingDomain(model.getResourceSet());
        return new EsmEditingSession(model, domain, true);
    }

    /** Wraps an existing editing domain, such as the domain owned by a Sirius session. */
    public static EsmEditingSession of(TransactionalEditingDomain domain) {
        Resource resource = domain.getResourceSet().getResources().stream()
            .filter(candidate -> !candidate.getContents().isEmpty())
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("The editing domain has no model resource"));
        EsmModel model = EsmModel.buildEsmModel()
            .uri(resource.getURI())
            .resourceSet(domain.getResourceSet())
            .build();
        return new EsmEditingSession(model, domain, false);
    }

    /** Executes one commented, undoable model change. */
    public void execute(String comment, Runnable work) {
        execute(comment, work, Collections.emptyMap(), true);
    }

    private void execute(String comment, Runnable work, Map<?, ?> options, boolean track) {
        if (comment == null || comment.isBlank()) {
            throw new IllegalArgumentException("A change comment is required");
        }
        Objects.requireNonNull(work, "work");
        Step parent = activeStep.get();
        Step step = new Step(comment);
        RuntimeException[] runtimeFailure = new RuntimeException[1];
        Error[] errorFailure = new Error[1];
        RecordingCommand command = new RecordingCommand(domain, comment, comment) {
            @Override
            protected void doExecute() {
                Step previous = activeStep.get();
                activeStep.set(step);
                try {
                    work.run();
                } catch (RuntimeException exception) {
                    runtimeFailure[0] = exception;
                    throw exception;
                } catch (Error error) {
                    errorFailure[0] = error;
                    throw error;
                } finally {
                    if (previous == null) {
                        activeStep.remove();
                    } else {
                        activeStep.set(previous);
                    }
                }
            }
        };
        step.command = command;
        validationFailure.remove();
        try {
            commandStack.execute(command, options);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while executing " + comment, exception);
        } catch (RollbackException exception) {
            String message = validationFailure.get();
            if (message != null) {
                throw new ValidationException(message, exception);
            }
            rethrowOriginal(runtimeFailure[0], errorFailure[0]);
            throw new IllegalStateException("Transaction rolled back: " + comment, exception);
        } catch (RuntimeException exception) {
            rethrowOriginal(runtimeFailure[0], errorFailure[0]);
            throw exception;
        } finally {
            validationFailure.remove();
        }
        rethrowOriginal(runtimeFailure[0], errorFailure[0]);
        if (track) {
            if (parent == null) {
                appliedSteps.add(step);
                redoSteps.clear();
            } else {
                parent.children.add(step);
            }
        }
    }

    private static void rethrowOriginal(RuntimeException runtimeFailure, Error errorFailure) {
        if (runtimeFailure != null) {
            throw runtimeFailure;
        }
        if (errorFailure != null) {
            throw errorFailure;
        }
    }

    public boolean canUndo() {
        return commandStack.canUndo();
    }

    public void undo() {
        Command command = commandStack.getUndoCommand();
        commandStack.undo();
        if (!appliedSteps.isEmpty() && appliedSteps.get(appliedSteps.size() - 1).command == command) {
            redoSteps.push(appliedSteps.remove(appliedSteps.size() - 1));
        }
    }

    public boolean canRedo() {
        return commandStack.canRedo();
    }

    public void redo() {
        Command command = commandStack.getRedoCommand();
        commandStack.redo();
        if (!redoSteps.isEmpty() && redoSteps.peek().command == command) {
            appliedSteps.add(redoSteps.pop());
        }
    }

    /** Returns comments since the last save/flush, with nested comments indented. */
    public List<String> getComments() {
        List<String> result = new ArrayList<>();
        appliedSteps.forEach(step -> step.appendComments(result, 0));
        return Collections.unmodifiableList(result);
    }

    public Validation getValidation() {
        return validation;
    }

    public void setValidation(Validation validation) {
        this.validation = Objects.requireNonNull(validation, "validation");
    }

    public boolean isDirty() {
        return commandStack instanceof BasicCommandStack
            ? ((BasicCommandStack) commandStack).isSaveNeeded()
            : !appliedSteps.isEmpty();
    }

    /** Saves the model, marks the command stack clean and starts a new comment checkpoint. */
    public void save() {
        try {
            primaryResource.save(Collections.emptyMap());
        } catch (IOException exception) {
            throw new IllegalStateException("Could not save ESM model", exception);
        }
        if (commandStack instanceof BasicCommandStack) {
            ((BasicCommandStack) commandStack).saveIsDone();
        }
        appliedSteps.clear();
        redoSteps.clear();
    }

    /** Clears undo/redo history and comments. */
    public void flush() {
        commandStack.flush();
        appliedSteps.clear();
        redoSteps.clear();
    }

    /** Runs a write transaction without adding it to undo history or the comment list. */
    public void run(Runnable work) {
        Objects.requireNonNull(work, "work");
        if (!(domain instanceof InternalTransactionalEditingDomain)) {
            throw new IllegalStateException("The editing domain cannot start an unrecorded write transaction");
        }
        InternalTransaction transaction;
        try {
            transaction = ((InternalTransactionalEditingDomain) domain)
                .startTransaction(false, Collections.emptyMap());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while starting an ESM transaction", exception);
        }
        validationFailure.remove();
        try {
            work.run();
            transaction.commit();
        } catch (RollbackException exception) {
            String message = validationFailure.get();
            if (message != null) {
                throw new ValidationException(message, exception);
            }
            throw new IllegalStateException("Unrecorded ESM transaction rolled back", exception);
        } catch (RuntimeException | Error exception) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw exception;
        } finally {
            validationFailure.remove();
        }
    }

    public TransactionalEditingDomain getEditingDomain() {
        return domain;
    }

    public EsmModel getModel() {
        return model;
    }

    @Override
    public void close() {
        dispose();
    }

    /** Removes listeners and disposes only a domain created by this session. */
    public void dispose() {
        domain.removeResourceSetListener(validationListener);
        if (ownsDomain) {
            domain.dispose();
        }
    }
}
