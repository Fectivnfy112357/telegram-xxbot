package com.telegram.bot;

import com.alibaba.fastjson2.JSONObject;
import netscape.javascript.JSObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.commands.SetMyCommands;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.commands.BotCommand;
import org.telegram.telegrambots.meta.api.objects.commands.scope.BotCommandScopeDefault;
import org.telegram.telegrambots.meta.api.objects.message.MaybeInaccessibleMessage;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.ArrayList;
import java.util.List;

@Component
public class MyAmazingBot implements SpringLongPollingBot, LongPollingSingleThreadUpdateConsumer {

    private final TelegramClient telegramClient;
    private final String token;

    public MyAmazingBot(TelegramClient telegramClient, @Value("${botToken}") String token) {
        this.telegramClient = telegramClient;
        this.token = token;
        setBotCommands();
    }

    @Override
    public String getBotToken() {
        return token;
    }

    @Override
    public LongPollingUpdateConsumer getUpdatesConsumer() {
        return this;
    }

    /**
     * 设置机器人的内置命令
     */
    private void setBotCommands() {
        List<BotCommand> commands = new ArrayList<>();
        commands.add(new BotCommand("/image", "查看晓晓的私密照哦(=^▽^=)"));
        commands.add(new BotCommand("/offline", "向晓晓发起线下约会哦(=^▽^=)"));
        commands.add(new BotCommand("/online", "线上定制哦(=^▽^=)"));
        commands.add(new BotCommand("/threshold", "支付门槛哦(=^▽^=)"));

        try {
            telegramClient.execute(new SetMyCommands(commands, new BotCommandScopeDefault(), null));
        } catch (TelegramApiException e) {
            throw new RuntimeException("设置机器人命令失败", e);
        }
    }

    public void consume(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String message_text = update.getMessage().getText();
            //频道id
//            long chat_id = -1003041817833L;
            long chat_id = update.getMessage().getChatId();
            if (message_text.equals("/image")) {
                InlineKeyboardRow row = new InlineKeyboardRow();
                row.add(InlineKeyboardButton
                        .builder()
                        .text("自慰合集")
                        .callbackData("自慰合集")
                        .build());
                row.add(InlineKeyboardButton
                        .builder()
                        .text("JK")
                        .callbackData("JK")
                        .build());
                row.add(InlineKeyboardButton
                        .builder()
                        .text("白丝")
                        .callbackData("白丝")
                        .build());
                row.add(InlineKeyboardButton
                        .builder()
                        .text("黑丝")
                        .callbackData("黑丝")
                        .build());
                row.add(InlineKeyboardButton
                        .builder()
                        .text("旗袍")
                        .callbackData("旗袍")
                        .build());
                row.add(InlineKeyboardButton
                        .builder()
                        .text("腿照")
                        .callbackData("腿照")
                        .build());
                row.add(InlineKeyboardButton
                        .builder()
                        .text("果照")
                        .callbackData("果照")
                        .url("www.baidu.com")
                        .build());

                SendMessage message = SendMessage
                        .builder()
                        .chatId(chat_id)
                        .text("请选择类型(=^▽^=)：")
                        .replyMarkup(InlineKeyboardMarkup
                                .builder()
                                .keyboard(List.of(row))
                                .build())
                        .build();
                try {
                    telegramClient.execute(message);
                } catch (TelegramApiException e) {
                    e.printStackTrace();
                }
            }            // 处理/threshold命令
            else if (message_text.equals("/threshold")) {
                try {
                    // 创建支付链接
                    String payUrl = "www.baidu.com";

                    // 创建支付按钮
                    InlineKeyboardRow row = new InlineKeyboardRow();
                    row.add(InlineKeyboardButton
                            .builder()
                            .text("支付0.01元")
                            .url(payUrl) // 支付链接
                            .build());

                    SendMessage message = SendMessage
                            .builder()
                            .chatId(chat_id)
                            .text("请完成0.01元支付以继续(=^▽^=)：")
                            .replyMarkup(InlineKeyboardMarkup
                                    .builder()
                                    .keyboard(List.of(row))
                                    .build())
                            .build();
                    telegramClient.execute(message);
                } catch (Exception e) {
                    try {
                        SendMessage errorMsg = SendMessage
                                .builder()
                                .chatId(chat_id)
                                .text("支付链接生成失败，请稍后再试(＞﹏＜)")
                                .build();
                        telegramClient.execute(errorMsg);
                    } catch (TelegramApiException ex) {
                        ex.printStackTrace();
                    }
                    e.printStackTrace();
                }
            }else if (message_text.equals("/offline")) {
                try {
                    SendMessage message = SendMessage
                            .builder()
                            .chatId(chat_id)
                            .text("请完成0.01元支付以继续(=^▽^=)：")
                            .build();
                    telegramClient.execute(message);
                } catch (Exception e) {
                    try {
                        SendMessage errorMsg = SendMessage
                                .builder()
                                .chatId(chat_id)
                                .text("支付链接生成失败，请稍后再试(＞﹏＜)")
                                .build();
                        telegramClient.execute(errorMsg);
                    } catch (TelegramApiException ex) {
                        ex.printStackTrace();
                    }
                    e.printStackTrace();
                }
            }
        } else if (update.hasCallbackQuery()) {
            CallbackQuery callbackQuery = update.getCallbackQuery();
            String callbackData = callbackQuery.getData();
            Long chatId = update.getCallbackQuery().getMessage().getChatId();
            System.out.println(chatId);

            SendMessage message = SendMessage
                    .builder()
                    .chatId(chatId)
                    .text("正在查询：" + callbackData + "请稍后(=^▽^=)")
//                    .text("www.baidu.com")
                    .build();
            try {
                telegramClient.execute(message);
            } catch (TelegramApiException e) {
                throw new RuntimeException(e);
            }
        }
    }
}