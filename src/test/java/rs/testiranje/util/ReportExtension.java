package rs.testiranje.util;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;
import rs.testiranje.util.Logger.Status;

import java.util.Optional;

/** JUnit 5 ekstenzija: posle svakog testa upisuje naziv, opis i rezultat u izvestaj preko Logger klase. */
public class ReportExtension implements TestWatcher {

    @Override
    public void testSuccessful(ExtensionContext context) {
        Logger.logTest(context.getDisplayName(), description(context), Status.PROSAO, null);
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        Logger.logTest(context.getDisplayName(), description(context), Status.PAO, reason(cause));
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        Logger.logTest(context.getDisplayName(), description(context), Status.PRESKOCEN, reason(cause));
    }

    @Override
    public void testDisabled(ExtensionContext context, Optional<String> reason) {
        Logger.logTest(context.getDisplayName(), description(context), Status.PRESKOCEN, reason.orElse(null));
    }

    private static String description(ExtensionContext context) {
        return context.getTestMethod()
                .map(m -> m.getAnnotation(Description.class))
                .map(Description::value)
                .orElse("-");
    }

    private static String reason(Throwable cause) {
        if (cause == null) {
            return null;
        }
        String msg = cause.getMessage() == null ? "" : cause.getMessage().split("\\R")[0];
        return cause.getClass().getSimpleName() + ": " + msg;
    }
}
