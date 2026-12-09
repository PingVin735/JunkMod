package me.PingVin735.junkmod.event;

import me.PingVin735.junkmod.ModAttachment;
import me.PingVin735.junkmod.disorder.DisorderManager;
import me.PingVin735.junkmod.disorder.DisorderRegistry;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.network.chat.Component;


public class ModEvents {


    public static void initialize() {
//        UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
//            if (!level.isClientSide() && hand == InteractionHand.MAIN_HAND){
//                BlockPos pos = hitResult.getBlockPos();
//                BlockState state = level.getBlockState(pos);
//                if (state.getBlock() == ModBlocks.FUN_BLOCK){
//                    player.sendSystemMessage(Component.literal("Ебать больно!"));
//                    //return InteractionResult.SUCCESS;
//                }
//            }
//            return InteractionResult.PASS;
//        });

        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register(((message, sender, boundChatType) -> {
            String content = message.signedContent();
            if (content.equals("&psych")){
                //sender.setAttached(ModAttachment.PLAYER_DISORDER_ID, DisorderRegistry.getRandomID());
                DisorderManager.setDisorger(sender, "pyromania");
                sender.sendSystemMessage(Component.literal("Ты психопат ебучий? какой? хз чекни"));
                return false;
            }
            else if (content.equals("&nopsych")) {
                DisorderManager.setDisorger(sender, "none");
                sender.sendSystemMessage(Component.literal("Ты больше не психопат ебучий"));
                return false;
            }
            return true;
        }));
    }

}
