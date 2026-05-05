package com.example.autobatch.mail;

import com.example.autobatch.config.AppConfig;
import com.example.autobatch.model.BatchResult;
import com.example.autobatch.model.CustomerResult;

import javax.activation.DataHandler;
import javax.activation.FileDataSource;
import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Multipart;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import java.io.File;
import java.util.Date;
import java.util.Properties;

public final class MailNotifier {
    private MailNotifier() {
    }

    public static void send(final AppConfig config, BatchResult result) throws Exception {
        if (!config.isMailEnabled()) {
            return;
        }
        Properties props = new Properties();
        props.put("mail.smtp.host", config.getMailSmtpHost());
        props.put("mail.smtp.port", String.valueOf(config.getMailSmtpPort()));
        props.put("mail.smtp.auth", String.valueOf(config.isMailAuth()));

        Session session;
        if (config.isMailAuth()) {
            session = Session.getInstance(props, new Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(config.getMailUsername(), config.getMailPassword());
                }
            });
        } else {
            session = Session.getInstance(props);
        }

        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(config.getMailFrom()));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(config.getMailTo()));
        message.setSubject(subject(result), "UTF-8");
        message.setSentDate(new Date());

        Multipart multipart = new MimeMultipart();
        MimeBodyPart textPart = new MimeBodyPart();
        textPart.setText(body(result), "UTF-8");
        multipart.addBodyPart(textPart);

        File outputFile = result.getOutputFile();
        if (outputFile != null && outputFile.exists()) {
            MimeBodyPart attachment = new MimeBodyPart();
            FileDataSource source = new FileDataSource(outputFile);
            attachment.setDataHandler(new DataHandler(source));
            attachment.setFileName(javax.mail.internet.MimeUtility.encodeText(outputFile.getName(), "UTF-8", null));
            multipart.addBodyPart(attachment);
        }

        message.setContent(multipart);
        Transport.send(message);
    }

    private static String subject(BatchResult result) {
        if (result.getFatalError() != null || result.getFailureCount() > 0) {
            return "インデックス再構築 結果: 失敗あり";
        }
        return "インデックス再構築 結果: 正常終了";
    }

    private static String body(BatchResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append("インデックス再構築 処理結果").append('\n');
        sb.append("開始時刻: ").append(result.getStartedAt()).append('\n');
        sb.append("終了時刻: ").append(result.getEndedAt()).append('\n');
        if (result.getOutputFile() != null) {
            sb.append("結果ファイル: ").append(result.getOutputFile().getName()).append('\n');
        }
        sb.append("成功件数: ").append(result.getSuccessCount()).append('\n');
        sb.append("失敗件数: ").append(result.getFailureCount()).append('\n');

        if (result.getFatalError() != null) {
            sb.append('\n').append("致命的エラー: ").append(result.getFatalError().getMessage()).append('\n');
        }

        if (result.getFailureCount() > 0) {
            sb.append('\n').append("失敗顧客:").append('\n');
            for (CustomerResult customerResult : result.getCustomerResults()) {
                if (!customerResult.isSuccess()) {
                    sb.append(customerResult.getCustomerCode()).append(": ")
                            .append(customerResult.getErrorMessage()).append('\n');
                }
            }
        }
        return sb.toString();
    }
}
