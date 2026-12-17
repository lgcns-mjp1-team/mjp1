import { mutationOptions } from '@tanstack/react-query';

import { sendChatMessage } from './service';

export const aiChatMutations = {
  send: () =>
    mutationOptions({
      mutationFn: sendChatMessage
    })
};
