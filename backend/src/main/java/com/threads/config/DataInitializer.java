package com.threads.config;

import com.threads.model.Comment;
import com.threads.model.Post;
import com.threads.model.User;
import com.threads.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 测试数据初始化器
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           PostRepository postRepository,
                           CommentRepository commentRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) return;

        // 创建用户
        User user1 = createUser("我的账号", "user@example.com", "password", "这是我的个人简介 🚀", "myaccount");
        User user2 = createUser("技术达人", "tech@example.com", "password", "热爱技术分享，专注前端开发", "tech");
        User user3 = createUser("生活记录者", "life@example.com", "password", "记录生活的美好瞬间 📸", "life");
        User user4 = createUser("美食博主", "food@example.com", "password", "分享美食制作教程 🍳", "food");
        User user5 = createUser("旅行爱好者", "travel@example.com", "password", "环游世界，探索未知 ✈️", "travel");
        User user6 = createUser("健身达人", "fitness@example.com", "password", "坚持健身，健康生活 💪", "fitness");

        // 关注关系
        user1.getFollowing().add(user2);
        user1.getFollowing().add(user4);
        user2.getFollowers().add(user1);
        user4.getFollowers().add(user1);
        user1.setFollowingCount(2);
        user2.setFollowersCount(1);
        user4.setFollowersCount(1);

        user2.getFollowing().add(user1);
        user2.getFollowing().add(user3);
        user1.getFollowers().add(user2);
        user3.getFollowers().add(user2);
        user2.setFollowingCount(2);
        user1.setFollowersCount(user1.getFollowersCount() + 1);
        user3.setFollowersCount(1);

        userRepository.save(user1);
        userRepository.save(user2);
        userRepository.save(user3);
        userRepository.save(user4);
        userRepository.save(user5);
        userRepository.save(user6);

        // 创建帖子
        Post post1 = createPost("今天学习了 Vue 3 的新特性，Composition API 真的太强大了！\n\n代码组织更清晰，复用性也更好。推荐大家试试看。\n\n#Vue3 #前端开发", null, user2);
        post1.setLikeCount(128);
        post1.setCommentCount(2);
        post1.setRepostCount(5);

        Post post2 = createPost("周末去了海边，天气真好！\n\n阳光、沙滩、海浪，这就是我想要的生活。🌊☀️",
                "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800," +
                "https://images.unsplash.com/photo-1505118380757-91f5f5632de0?w=800", user3);
        post2.setLikeCount(256);
        post2.setCommentCount(3);
        post2.setRepostCount(12);

        Post post3 = createPost("今天尝试做了一道新菜，味道出乎意料的好！\n\n分享一下做法：\n1. 准备新鲜食材\n2. 掌握火候是关键\n3. 调味要恰到好处\n\n大家有什么拿手菜吗？评论区分享一下吧！🍳",
                "https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=800", user4);
        post3.setLikeCount(89);
        post3.setCommentCount(1);

        Post post4 = createPost("终于完成了这次长途旅行！\n\n走过了很多地方，见识了不同的风土人情。旅行的意义不在于去了哪里，而在于在路上学到了什么。\n\n期待下一次出发！✈️🗺️",
                "https://images.unsplash.com/photo-1488646953014-85cb44e25828?w=800," +
                "https://images.unsplash.com/photo-1476514525535-07fb3b4ae5f1?w=800," +
                "https://images.unsplash.com/photo-1502602898657-3e91760cbb34?w=800", user5);
        post4.setLikeCount(412);
        post4.setCommentCount(5);
        post4.setRepostCount(28);

        Post post5 = createPost("坚持健身第100天！💪\n\n从最初的举步维艰到现在享受每一次训练，身体和精神都发生了巨大的变化。\n\n记住，最重要的不是完美，而是坚持！\n\n#健身 #自律", null, user6);
        post5.setLikeCount(567);
        post5.setCommentCount(4);
        post5.setRepostCount(45);

        // 回复
        Post reply1 = createPost("说得太对了！Vue 3 的 Composition API 确实让代码组织更清晰 👍", null, user1);
        reply1.setReplyTo(post1.getId());
        reply1.setThreadRoot(post1.getId());
        reply1.setLikeCount(12);

        Post reply2 = createPost("我也在学 Vue 3，有什么好的学习资源推荐吗？", null, user4);
        reply2.setReplyTo(post1.getId());
        reply2.setThreadRoot(post1.getId());
        reply2.setLikeCount(5);

        // 评论
        Comment c1 = new Comment();
        c1.setContent("太厉害了，我也要加油！");
        c1.setPost(post5);
        c1.setUser(user1);
        commentRepository.save(c1);

        Comment c2 = new Comment();
        c2.setContent("坚持100天真的很不容易，向你学习");
        c2.setPost(post5);
        c2.setUser(user2);
        commentRepository.save(c2);

        Comment c3 = new Comment();
        c3.setContent("好美的海滩！这是在哪里？");
        c3.setPost(post2);
        c3.setUser(user5);
        commentRepository.save(c3);

        postRepository.save(post1);
        postRepository.save(post2);
        postRepository.save(post3);
        postRepository.save(post4);
        postRepository.save(post5);

        userRepository.flush();
        postRepository.flush();
    }

    private User createUser(String username, String email, String password, String bio, String seed) {
        User u = new User();
        u.setUsername(username);
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(password));
        u.setBio(bio);
        u.setAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=" + seed);
        return userRepository.save(u);
    }

    private Post createPost(String content, String images, User user) {
        Post p = new Post();
        p.setContent(content);
        p.setImages(images);
        p.setUser(user);
        return postRepository.save(p);
    }
}
