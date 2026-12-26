#ifndef CAMSWAP_HOOK_AUDIORECORD_H
#define CAMSWAP_HOOK_AUDIORECORD_H

#include <cstddef>
#include <cstdint>

// libaudioclient.so 里的 android::AudioRecord 是 Java AudioRecord 和任何
// C++ 直接调用者（例如 Telegram 的 voip 音频线程）共用的实现层。
// AAudio / OpenSL ES 的 hook 在这条路径上不会触发，所以单独补一条。

bool install_audiorecord_hooks();

// 已解码的整段 PCM（交错 int16），在 native 侧保存并预转成目标流格式。
void audiorecord_set_source_pcm(const int16_t* data, size_t samples, int sample_rate, int channels);
void audiorecord_clear_source_pcm();

// AudioRecord 的真实录音格式（Java 侧构造/启动时已知），用于预转换。
void audiorecord_note_stream_format(int sample_rate, int channels, int java_encoding);

// 注入开关：仅在“视频声音”状态为真时打开，其余状态一律原样放行。
void audiorecord_set_inject_enabled(bool enabled);

// 已装上 hook、已预转换、且开关打开，才返回 true。
bool audiorecord_hook_active();

#endif // CAMSWAP_HOOK_AUDIORECORD_H
