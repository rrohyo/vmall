package com.webshop.controller;

import com.webshop.domain.board.Qna;
import com.webshop.domain.member.Member;
import com.webshop.domain.product.Product;
import com.webshop.repository.MemberRepository;
import com.webshop.repository.ProductRepository;
import com.webshop.repository.QnaRepository;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.io.PrintWriter;
import java.time.LocalDateTime;

@Controller
@RequiredArgsConstructor
@RequestMapping("/qna")
public class QnaController {

    private final QnaRepository qnaRepository;
    private final ProductRepository productRepository;
    private final MemberRepository memberRepository;

    // ✅ 문의 등록 (팝업 알림)
    @PostMapping("/ask")
    public void addQuestion(@RequestParam Long productId,
                            @RequestParam String question,
                            @AuthenticationPrincipal User user,
                            HttpServletResponse response) throws Exception {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        if (user == null) {
            out.println("<script>alert('로그인 후 문의를 등록할 수 있습니다.'); location.href='/member/login';</script>");
            out.close();
            return;
        }

        Product product = productRepository.findById(productId).orElse(null);
        Member member = memberRepository.findByMemberId(user.getUsername()).orElse(null);
        if (product == null || member == null) {
            out.println("<script>alert('잘못된 요청입니다.'); history.back();</script>");
            out.close();
            return;
        }

        Qna q = new Qna();
        q.setProduct(product);
        q.setMember(member);
        q.setQuestion(question);
        q.setCreatedAt(LocalDateTime.now());
        qnaRepository.save(q);

        out.println("<script>alert('문의가 등록되었습니다.'); location.href='/product/detail/" + productId + "#qna';</script>");
        out.close();
    }

    @PostMapping("/answer")
    public void answer(@RequestParam Long qnaId,
                       @RequestParam String answer,
                       @RequestParam Long productId,
                       @AuthenticationPrincipal User user,
                       HttpServletResponse response) throws Exception {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        if (user == null) {
            out.println("<script>alert('로그인 후 이용해주세요.'); location.href='/member/login';</script>");
            out.close();
            return;
        }

        Qna qna = qnaRepository.findById(qnaId).orElse(null);
        if (qna == null) {
            out.println("<script>alert('문의가 존재하지 않습니다.'); history.back();</script>");
            out.close();
            return;
        }

        Product product = qna.getProduct();
        Member author = product.getMember(); // ✅ 상품 등록자 (작성자)
        Member current = memberRepository.findByMemberId(user.getUsername()).orElse(null);

        if (current == null || author == null || !current.getId().equals(author.getId())) {
            out.println("<script>alert('상품 등록자만 답변할 수 있습니다.'); history.back();</script>");
            out.close();
            return;
        }

        qna.setAnswer(answer);
        qna.setAnswered(true);
        qna.setAnsweredAt(LocalDateTime.now());
        qnaRepository.save(qna);

        out.println("<script>alert('답변이 등록되었습니다.'); location.href='/product/detail/" + productId + "#qna';</script>");
        out.close();
    }

}
