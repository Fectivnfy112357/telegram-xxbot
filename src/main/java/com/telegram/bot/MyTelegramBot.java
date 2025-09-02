//package com.telegram.bot;
//
//import com.alibaba.fastjson2.JSONObject;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Component;
//import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
//import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;
//import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
//import org.telegram.telegrambots.meta.api.methods.commands.SetMyCommands;
//import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
//import org.telegram.telegrambots.meta.api.objects.Update;
//import org.telegram.telegrambots.meta.api.objects.User;
//import org.telegram.telegrambots.meta.api.objects.chatmember.ChatMember;
//import org.telegram.telegrambots.meta.api.objects.chatmember.ChatMemberMember;
//import org.telegram.telegrambots.meta.api.objects.chatmember.ChatMemberUpdated;
//import org.telegram.telegrambots.meta.api.objects.commands.BotCommand;
//import org.telegram.telegrambots.meta.api.objects.commands.scope.BotCommandScopeDefault;
//import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
//import org.telegram.telegrambots.meta.generics.TelegramClient;
//
//import java.util.ArrayList;
//import java.util.List;
//
////@Component
//public class MyTelegramBot implements SpringLongPollingBot, LongPollingSingleThreadUpdateConsumer {
//
//
//    private final TelegramClient telegramClient;
//    private final String token;
//
//    public MyTelegramBot(TelegramClient telegramClient, @Value("${botToken}") String token) {
//        this.telegramClient = telegramClient;
//        this.token = token;
//        setBotCommands();
//    }
//
//    /**
//     * 设置机器人的内置命令
//     */
//    private void setBotCommands() {
//        List<BotCommand> commands = new ArrayList<>();
//        commands.add(new BotCommand("/start", "开始使用机器人"));
//        commands.add(new BotCommand("/help", "获取帮助信息"));
//        commands.add(new BotCommand("/info", "获取关于机器人的信息"));
//        commands.add(new BotCommand("/greet", "让机器人问候你"));
//
//        try {
//            telegramClient.execute(new SetMyCommands(commands, new BotCommandScopeDefault(), null));
//        } catch (TelegramApiException e) {
//            throw new RuntimeException("设置机器人命令失败", e);
//        }
//    }
//
//
//    @Override
//    public String getBotToken() {
//        return token;
//    }
//
//    @Override
//    public LongPollingUpdateConsumer getUpdatesConsumer() {
//        return this;
//    }
//
//    /**
//     * 处理成员变动事件（包括频道新用户加入）
//     */
//    private void handleChatMemberUpdate(ChatMemberUpdated chatMemberUpdate) {
//        // 获取变动前后的成员状态
//        ChatMember oldChatMember = chatMemberUpdate.getOldChatMember();
//        ChatMember newChatMember = chatMemberUpdate.getNewChatMember();
//        Long chatId = chatMemberUpdate.getChat().getId();
//
//        // 判断是否是"新用户加入"事件：从非成员变为成员
//        boolean isNewMember = (oldChatMember == null || !oldChatMember.getStatus().equals("member"))
//                && newChatMember instanceof ChatMemberMember;
//
//        if (isNewMember) {
//            User newUser = newChatMember.getUser();
//            // 过滤Bot自身
//            if (newUser.getIsBot()) {
//                return;
//            }
//            // 发送欢迎消息
//            String welcomeMessage = buildWelcomeMessage(newUser);
//            sendMessage(chatId, welcomeMessage);
//        }
//    }
//
//    // 单线程处理更新（每次处理一个Update）
//    @Override
//    public void consume(Update update) {
//        System.out.println(JSONObject.toJSONString(update));
//        // 1. 处理频道/群组的成员变动事件（重点）
//        if (update.hasChatMember()) {
//            handleChatMemberUpdate(update.getChatMember());
//        }
//        // 处理消息类型更新
//        if (update.hasMessage()) {
//            // 检测新用户加入
//            if (update.getMessage().getNewChatMembers() != null
//                    && !update.getMessage().getNewChatMembers().isEmpty()) {
//                handleNewMembers(update);
//            }
//            // 处理文本消息和命令
//            else if (update.getMessage().hasText()) {
//                handleTextMessage(update);
//            }
//        }
//    }
//
//    // 处理新成员加入
//    private void handleNewMembers(Update update) {
//        var message = update.getMessage();
//        Long chatId = message.getChatId();
//        List<User> newMembers = message.getNewChatMembers();
//
//        for (User member : newMembers) {
//            // 跳过Bot自身
//            if (member.getIsBot()) {
//                continue;
//            }
//
//            // 构建欢迎消息
//            String welcomeText = buildWelcomeMessage(member);
//            sendMessage(chatId, welcomeText);
//        }
//    }
//
//    // 构建欢迎消息
//    private String buildWelcomeMessage(User user) {
//        String fullName = user.getFirstName();
//        if (user.getLastName() != null) {
//            fullName += " " + user.getLastName();
//        }
//
//        return String.format(
//                "👋 欢迎 %s 加入本群！\n\n" +
//                        "请遵守群规，文明交流。\n" +
//                        "发送 /help 可以查看机器人功能~",
//                fullName
//        );
//    }
//
//    // 处理文本消息和命令
//    private void handleTextMessage(Update update) {
//        var message = update.getMessage();
//        String text = message.getText();
//        Long chatId = message.getChatId();
//
//        // 处理命令
//        if (text.startsWith("/")) {
//            handleCommand(chatId, text);
//        } else {
//            // 普通消息回复（可选功能）
//             sendMessage(chatId, "已收到你的消息：" + text);
//        }
//    }
//
//    // 处理命令
//    private void handleCommand(Long chatId, String command) {
//        String response;
//        switch (command) {
//            case "/start":
//                response = "你好！我是群管理机器人，会自动欢迎新成员~";
//                break;
//            case "/help":
//                response = "📢 我的功能：\n" +
//                        "- 自动欢迎新成员\n" +
//                        "- 回复 /start 查看介绍\n" +
//                        "- 回复 /help 查看帮助";
//                break;
//            default:
//                response = "未知命令，请使用 /start 或 /help";
//        }
//        sendMessage(chatId, response);
//    }
//
//    // 发送消息工具方法
//    private void sendMessage(Long chatId, String text) {
//        SendMessage message = SendMessage.builder()
//                .chatId(chatId.toString())
//                .text(text)
//                .build();
//
//        try {
//            telegramClient.execute(message);
//        } catch (TelegramApiException e) {
//            System.err.println("发送消息失败：" + e.getMessage());
//            e.printStackTrace();
//        }
//    }
//
//    // 初始化Bot命令（显示在Telegram的命令菜单中）
//    private void initializeCommands() {
//        List<BotCommand> commands = new ArrayList<>();
//        commands.add(new BotCommand("/start", "开始使用机器人"));
//        commands.add(new BotCommand("/help", "查看帮助信息"));
//
//        try {
//            telegramClient.execute(SetMyCommands.builder()
//                    .commands(commands)
//                    .scope(new BotCommandScopeDefault())
//                    .build());
//            System.out.println("Bot命令初始化成功");
//        } catch (TelegramApiException e) {
//            System.err.println("初始化命令失败：" + e.getMessage());
//            e.printStackTrace();
//        }
//    }
//}
