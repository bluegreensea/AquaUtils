package bluesea.aquautils.util;

import com.velocitypowered.api.util.Dialog;
import net.kyori.adventure.nbt.BinaryTag;
import net.kyori.adventure.nbt.CompoundBinaryTag;
import net.kyori.adventure.nbt.ListBinaryTag;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.jetbrains.annotations.NotNull;

public class DialogEx extends Dialog {

    public DialogEx(TextComponent title, Type type) {
        super(title, type);
    }

    public final ListBinaryTag.Builder<BinaryTag> actionsTag = ListBinaryTag.builder();

    public CompoundBinaryTag dialogAction(String actionId) {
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

    public DialogEx customDialogAction(TextComponent label, Integer width, String actionId) {
        actionsTag.add(
            CompoundBinaryTag.builder()
                .putString("label", PlainTextComponentSerializer.plainText().serialize(label))
                .putInt("width", width)
                .put(dialogAction(actionId))
                .build()
        );
        return this;
    }

    public DialogEx customDialogAction(TextComponent label, String actionId) {
        return customDialogAction(label, 100, actionId);
    }

    public DialogEx body(@NotNull CompoundBinaryTag body) {
        this.builder().put("body", body);
        return this;
    }

    public DialogEx columns(int columns) {
        this.builder().putInt("columns", columns);
        return this;
    }
}
