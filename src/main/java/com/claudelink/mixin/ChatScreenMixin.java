package com.claudelink.mixin;

import com.claudelink.ClaudelinkLog;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin to intercept chat messages for logging/parsing.
 */
@Mixin(ChatScreen.class)
public class ChatScreenMixin {

    @Inject(method = "sendMessage", at = @At("HEAD"))
    private void onSendMessage(String message, CallbackInfo ci) {
        ClaudelinkLog.debug("Chat sent: " + message);
    }

    @Inject(method = "addMessage", at = @At("HEAD"))
    private void onAddMessage(Text message, CallbackInfo ci) {
        // Could parse server messages here
    }
}