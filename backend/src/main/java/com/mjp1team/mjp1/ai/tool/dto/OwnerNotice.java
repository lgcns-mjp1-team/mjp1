package com.mjp1team.mjp1.ai.tool.dto;

/** 본인 정보를 돌려주는 Tool 결과에 붙이는 안내 문구. LLM이 답변 첫 줄에 그대로 쓰게 한다. */
public final class OwnerNotice {
    public static final String TEXT = "로그인한 계정 기준 정보입니다.";

    private OwnerNotice() {}
}
