package com.threads.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 发帖/回复请求 DTO
 */
public class PostRequest {

    @NotBlank(message = "内容不能为空")
    @Size(max = 2000, message = "内容不能超过2000字符")
    private String content;

    private String replyTo;
    private String repostOf;

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getReplyTo() { return replyTo; }
    public void setReplyTo(String replyTo) { this.replyTo = replyTo; }

    public String getRepostOf() { return repostOf; }
    public void setRepostOf(String repostOf) { this.repostOf = repostOf; }
}
