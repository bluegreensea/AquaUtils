package bluesea.aquautils.util;

import com.velocitypowered.api.util.Dialog;
import net.kyori.adventure.nbt.BinaryTag;
import net.kyori.adventure.nbt.CompoundBinaryTag;
import net.kyori.adventure.nbt.ListBinaryTag;
import net.kyori.adventure.nbt.TagStringIO;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.util.function.Consumer;

public class DialogEx extends Dialog {
    private static final Logger LOGGER = LoggerFactory.getLogger(DialogEx.class);

    public DialogEx(TextComponent title, Dialog.Type type) {
        super(title, type);
    }

    private final ListBinaryTag.Builder<BinaryTag> actionsTag = ListBinaryTag.builder();

    public static class Action {
        public static CompoundBinaryTag custom(String actionId) {
            return CompoundBinaryTag.builder()
                .put(
                    "action",
                    CompoundBinaryTag.builder()
                        .putString("type", "dynamic/custom")
                        .putString("id", actionId)
                        .build()
                )
                .build();
        }

        private static CompoundBinaryTag action(Component label, int width, Consumer<CompoundBinaryTag.Builder> extra) {
            CompoundBinaryTag.Builder action = CompoundBinaryTag.builder();
            action.putString("label", PlainTextComponentSerializer.plainText().serialize(label));
            try {
                String jsonString = GsonComponentSerializer.gson().serialize(label);
                action.put("label", TagStringIO.tagStringIO().asTag(jsonString));
            } catch (IOException e) {
                LOGGER.error("", e);
            }
            action.putInt("width", width);
            extra.accept(action);
            return action.build();
        }

        public static CompoundBinaryTag back() {
            return action(Component.translatable("gui.back"), 200, (ignored) -> {});
        }
    }

    public DialogEx customDialogAction(TextComponent label, Integer width, String actionId) {
        actionsTag.add(Action.action(label, width, (builder) -> builder.put(Action.custom(actionId))));
        return this;
    }

    public DialogEx customDialogAction(TextComponent label, String actionId) {
        return customDialogAction(label, 100, actionId);
    }

    public DialogEx actionsBuild() {
        this.builder().put("actions", this.actionsTag.build());
        return this;
    }

    public DialogEx body(@NotNull CompoundBinaryTag body) {
        this.builder().put("body", body);
        return this;
    }

    public DialogEx columns(int columns) {
        this.builder().putInt("columns", columns);
        return this;
    }

    public DialogEx exitAction() {
        this.builder().put("exit_action", Action.back());
        return this;
    }
}
