package bookstore.testutil;

import org.testng.SkipException;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/** Helps to test Swing components. */
public class Ui {

    private Ui() {
    }

    /** Runs the action on the Swing thread, closes all message dialogs and returns their texts. */
    public static List<String> run(Runnable action) {
        return run(action, dialog -> {
            throw new AssertionError("Unexpected dialog: " + dialog.getTitle());
        });
    }

    /** Like {@link #run(Runnable)}, but passes every dialog that is not a message to the handler and closes it afterwards. */
    public static List<String> run(Runnable action, Consumer<JDialog> dialogHandler) {
        if (GraphicsEnvironment.isHeadless()) {
            throw new SkipException("This test needs a screen");
        }
        List<String> messages = new ArrayList<>();
        List<Throwable> errors = new ArrayList<>();
        Set<JDialog> handled = new HashSet<>();

        Timer timer = new Timer(50, e -> {
            for (Window window : Window.getWindows()) {
                if (window instanceof JDialog && window.isVisible() && handled.add((JDialog) window)) {
                    JDialog dialog = (JDialog) window;
                    try {
                        List<JOptionPane> message = findAll(dialog.getContentPane(), JOptionPane.class);
                        if (message.isEmpty()) {
                            dialogHandler.accept(dialog);
                        } else {
                            messages.add(message.get(0).getMessage().toString());
                        }
                    } catch (Throwable t) {
                        errors.add(t);
                    } finally {
                        dialog.dispose();
                    }
                }
            }
        });
        timer.setCoalesce(false); // the timer must go on while a handler opens another dialog

        try {
            SwingUtilities.invokeAndWait(() -> {
                timer.start();
                try {
                    action.run();
                } catch (Throwable t) {
                    errors.add(t);
                } finally {
                    timer.stop();
                }
            });
        } catch (Exception e) {
            throw new AssertionError(e);
        }
        if (!errors.isEmpty()) {
            throw new AssertionError("Error on the Swing thread: " + errors.get(0), errors.get(0));
        }
        return messages;
    }

    /** All components of the given type inside the container, in the order they were added. */
    public static <C> List<C> findAll(Container container, Class<C> type) {
        List<C> found = new ArrayList<>();
        for (Component component : container.getComponents()) {
            if (type.isInstance(component)) {
                found.add(type.cast(component));
            } else if (component instanceof Container) {
                found.addAll(findAll((Container) component, type));
            }
        }
        return found;
    }

    public static <C> C find(Container container, Class<C> type) {
        return findAll(container, type).get(0);
    }

    public static JButton button(Container container, String text) {
        return findAll(container, JButton.class).stream()
                .filter(b -> text.equals(b.getText()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No button " + text));
    }

    public static List<String> labels(Container container) {
        List<String> texts = new ArrayList<>();
        findAll(container, JLabel.class).forEach(label -> texts.add(label.getText()));
        return texts;
    }
}
